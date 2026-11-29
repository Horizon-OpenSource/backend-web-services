package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalCarbonFootprintService;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalCarbonFootprintService.FootprintResultRecord;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carbon footprint results that an external system consults with the API key of its organization (TS-03). */
@Service
public class FootprintResultsQueryService {
    private static final Pattern PERIOD = Pattern.compile("^(?!0000)\\d{4}-(0[1-9]|1[0-2])$");

    private final ExternalCarbonFootprintService carbonFootprint;

    public FootprintResultsQueryService(ExternalCarbonFootprintService carbonFootprint) {
        this.carbonFootprint = carbonFootprint;
    }

    /** Latest result of every calculated period of the organization, most recent period first. */
    @Transactional(readOnly = true)
    public List<FootprintResultRecord> resultsOf(ApiKey apiKey) {
        return carbonFootprint.resultsOf(apiKey.getOrganizationId());
    }

    /**
     * Result of one period.
     *
     * @throws ResourceNotFoundException when the period has no calculated result
     */
    @Transactional(readOnly = true)
    public FootprintResultRecord resultOf(ApiKey apiKey, String period) {
        if (period == null || !PERIOD.matcher(period).matches()) {
            throw new IllegalArgumentException("period must be a valid YYYY-MM");
        }
        return carbonFootprint.resultOf(apiKey.getOrganizationId(), period)
                .orElseThrow(() -> new ResourceNotFoundException("There are no carbon footprint results for the period"));
    }
}
