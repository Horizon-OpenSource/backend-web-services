package com.horizon.ecotrack.platform.dataintegration.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Aggregate root that records one import of activity data, from a CSV file or from an external system,
 * with the number of accepted rows and the rows that were rejected (US-41).
 */
@Entity
@Table(name = "import_batches")
public class ImportBatch {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 8, updatable = false)
    private IntegrationChannel channel;
    /** File name for CSV imports, or the name of the API key for external systems. */
    @Column(name = "source_name", nullable = false, length = 255, updatable = false)
    private String sourceName;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24, updatable = false)
    private ImportStatus status;
    @Column(name = "total_rows", nullable = false, updatable = false)
    private int totalRows;
    @Column(name = "accepted_rows", nullable = false, updatable = false)
    private int acceptedRows;
    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "import_row_issues", joinColumns = @JoinColumn(name = "import_batch_id"),
            foreignKey = @ForeignKey(name = "fk_import_row_issue_batch"))
    @OrderBy("rowNumber")
    private List<RowIssue> issues = new ArrayList<>();
    @Column(name = "imported_at", nullable = false, updatable = false)
    private Instant importedAt;

    protected ImportBatch() {}

    /**
     * @param acceptedRows rows registered in Emissions Management
     * @param issues       rows that were rejected, with the reason
     */
    public ImportBatch(Long organizationId, IntegrationChannel channel, String sourceName, int acceptedRows,
                       List<RowIssue> issues, Instant importedAt) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("organizationId must be a positive number");
        }
        if (channel == null) throw new IllegalArgumentException("channel is required");
        if (sourceName == null || sourceName.isBlank()) throw new IllegalArgumentException("sourceName is required");
        if (acceptedRows < 0) throw new IllegalArgumentException("acceptedRows cannot be negative");
        if (importedAt == null) throw new IllegalArgumentException("importedAt is required");
        List<RowIssue> rejected = issues == null ? List.of() : issues;
        if (acceptedRows + rejected.size() == 0) throw new IllegalArgumentException("An import must have at least one row");
        this.id = UUID.randomUUID().toString();
        this.organizationId = organizationId;
        this.channel = channel;
        String name = sourceName.strip();
        this.sourceName = name.length() > 255 ? name.substring(0, 255) : name;
        this.acceptedRows = acceptedRows;
        this.issues = new ArrayList<>(rejected.stream().sorted(Comparator.comparingInt(RowIssue::getRowNumber)).toList());
        this.totalRows = acceptedRows + this.issues.size();
        this.status = acceptedRows == 0 ? ImportStatus.REJECTED
                : this.issues.isEmpty() ? ImportStatus.COMPLETED : ImportStatus.PARTIALLY_COMPLETED;
        this.importedAt = importedAt;
    }

    public String getId() { return id; }
    public Long getOrganizationId() { return organizationId; }
    public IntegrationChannel getChannel() { return channel; }
    public String getSourceName() { return sourceName; }
    public ImportStatus getStatus() { return status; }
    public int getTotalRows() { return totalRows; }
    public int getAcceptedRows() { return acceptedRows; }
    public int getRejectedRows() { return issues.size(); }
    public List<RowIssue> getIssues() { return List.copyOf(issues); }
    public Instant getImportedAt() { return importedAt; }
}
