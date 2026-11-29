package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalEmissionsService;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalEmissionsService.ActivityRecord;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalEmissionsService.SourceReference;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ActivityRow;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ActivityRowRules;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import com.horizon.ecotrack.platform.dataintegration.domain.model.CsvActivityFile;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import com.horizon.ecotrack.platform.dataintegration.domain.model.IntegrationChannel;
import com.horizon.ecotrack.platform.dataintegration.domain.model.RowIssue;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ImportBatchRepository;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Imports activity data from CSV files (US-41) and from external systems. Valid rows are registered in
 * Emissions Management; invalid rows are rejected and reported with the reason.
 */
@Service
public class ActivityImportService {
    private static final Pattern PERIOD = Pattern.compile("^(?!0000)\\d{4}-(0[1-9]|1[0-2])$");
    public static final int MAX_API_RECORDS = 1000;

    private final ImportBatchRepository batches;
    private final ExternalEmissionsService emissions;
    private final ExternalOrganizationService organizations;
    private final Clock clock;

    @Autowired
    public ActivityImportService(ImportBatchRepository batches, ExternalEmissionsService emissions,
                                 ExternalOrganizationService organizations) {
        this(batches, emissions, organizations, Clock.systemUTC());
    }

    public ActivityImportService(ImportBatchRepository batches, ExternalEmissionsService emissions,
                                 ExternalOrganizationService organizations, Clock clock) {
        this.batches = batches;
        this.emissions = emissions;
        this.organizations = organizations;
        this.clock = clock;
    }

    /** Reads and validates the file without registering anything. */
    @Transactional(readOnly = true)
    public ImportPreview preview(Long organizationId, String fileName, String content) {
        organizations.ensureOrganizationExists(organizationId);
        String validName = csvFileName(fileName);
        var parsed = CsvActivityFile.parse(content);
        var checked = check(organizationId, parsed.rows(), parsed.issues());
        List<ImportPreview.ValidRow> validRows = checked.valid().stream().map(row -> {
            SourceReference source = row.source();
            ActivityRow data = row.row();
            return new ImportPreview.ValidRow(data.rowNumber(), source.emissionSourceId(), source.name(),
                    source.facilityName(), source.scope(), data.period(), data.quantity(), data.unit());
        }).toList();
        return new ImportPreview(validName, parsed.totalRows(), validRows, checked.issues());
    }

    /** Registers the valid rows of the file and keeps the result in the import history. */
    @Transactional
    public ImportBatch importCsv(Long organizationId, String fileName, String content) {
        organizations.ensureOrganizationExists(organizationId);
        String validName = csvFileName(fileName);
        var parsed = CsvActivityFile.parse(content);
        return register(organizationId, IntegrationChannel.CSV, validName, parsed.rows(), parsed.issues());
    }

    /** Registers the records sent by an external system with the API key of its organization. */
    @Transactional
    public ImportBatch importFromExternalSystem(ApiKey apiKey, List<ActivityRow> records) {
        if (records == null || records.isEmpty()) throw new IllegalArgumentException("records must have at least one record");
        if (records.size() > MAX_API_RECORDS) {
            throw new IllegalArgumentException("records can have at most " + MAX_API_RECORDS + " records");
        }
        List<ActivityRow> wellFormed = new ArrayList<>();
        List<RowIssue> issues = new ArrayList<>();
        for (ActivityRow record : records) {
            List<String> problems = ActivityRowRules.problemsOf(record);
            if (problems.isEmpty()) {
                wellFormed.add(new ActivityRow(record.rowNumber(), record.emissionSourceId().strip(),
                        record.period().strip(), record.quantity(), record.unit().strip()));
            } else {
                issues.add(new RowIssue(record.rowNumber(), String.join("; ", problems)));
            }
        }
        return register(apiKey.getOrganizationId(), IntegrationChannel.API, apiKey.getName(), wellFormed, issues);
    }

    @Transactional(readOnly = true)
    public List<ImportBatch> history(Long organizationId) {
        organizations.ensureOrganizationExists(organizationId);
        return batches.findAll(organizationId);
    }

    /** Activity data of the organization of the API key for one period, for external systems. */
    @Transactional(readOnly = true)
    public List<ActivityRecord> activityDataOf(ApiKey apiKey, String period) {
        if (period == null || !PERIOD.matcher(period).matches()) {
            throw new IllegalArgumentException("period must be a valid YYYY-MM");
        }
        return emissions.activityDataOf(apiKey.getOrganizationId(), period);
    }

    private ImportBatch register(Long organizationId, IntegrationChannel channel, String sourceName,
                                 List<ActivityRow> rows, List<RowIssue> formatIssues) {
        var checked = check(organizationId, rows, formatIssues);
        // Rows are validated with the same rules as Emissions Management before registering them, so the
        // registration does not fail; if it did, the transaction rolls back and nothing is imported.
        checked.valid().forEach(row -> emissions.register(row.row(), channel));
        return batches.save(new ImportBatch(organizationId, channel, sourceName, checked.valid().size(),
                checked.issues(), clock.instant()));
    }

    /** Keeps the rows whose source belongs to the organization and that are not repeated in the same import. */
    private Checked check(Long organizationId, List<ActivityRow> rows, List<RowIssue> formatIssues) {
        List<CheckedRow> valid = new ArrayList<>();
        List<RowIssue> issues = new ArrayList<>(formatIssues);
        Map<String, SourceReference> sources = new HashMap<>();
        Map<String, Integer> seen = new HashMap<>();
        for (ActivityRow row : rows) {
            SourceReference source = sources.computeIfAbsent(row.emissionSourceId(),
                    id -> emissions.source(id).orElse(null));
            if (source == null || !source.organizationId().equals(organizationId)) {
                issues.add(new RowIssue(row.rowNumber(), "The emission source does not exist in the organization"));
                continue;
            }
            String key = row.emissionSourceId() + "|" + row.period();
            Integer firstRow = seen.putIfAbsent(key, row.rowNumber());
            if (firstRow != null) {
                issues.add(new RowIssue(row.rowNumber(), "Repeats the emission source and period of row " + firstRow));
                continue;
            }
            valid.add(new CheckedRow(row, source));
        }
        issues.sort((a, b) -> Integer.compare(a.getRowNumber(), b.getRowNumber()));
        return new Checked(valid, issues);
    }

    private static String csvFileName(String fileName) {
        String name = Optional.ofNullable(fileName).map(String::strip).orElse("");
        if (!name.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new IllegalArgumentException("Only CSV files can be imported");
        }
        return name;
    }

    private record CheckedRow(ActivityRow row, SourceReference source) {}

    private record Checked(List<CheckedRow> valid, List<RowIssue> issues) {}
}
