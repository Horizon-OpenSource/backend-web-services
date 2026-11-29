package com.horizon.ecotrack.platform.dataintegration.application.acl;

import com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl.CarbonFootprintContextFacade;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer between Data Integration and Carbon Footprint Calculation. External systems read the
 * official results through the published facade, never through the Carbon Footprint Calculation repositories.
 */
@Service("dataIntegrationExternalCarbonFootprintService")
public class ExternalCarbonFootprintService {

    /** Official result of one period, in kgCO2e, as it is returned to an external system. */
    public record FootprintResultRecord(String calculationId, String period, Instant calculatedAt, BigDecimal totalKgCo2e,
                                        BigDecimal scope1KgCo2e, BigDecimal scope2KgCo2e, BigDecimal scope3KgCo2e) {}

    private final CarbonFootprintContextFacade carbonFootprintContextFacade;

    public ExternalCarbonFootprintService(CarbonFootprintContextFacade carbonFootprintContextFacade) {
        this.carbonFootprintContextFacade = carbonFootprintContextFacade;
    }

    public Optional<FootprintResultRecord> resultOf(Long organizationId, String period) {
        return carbonFootprintContextFacade.resultOf(organizationId, period).map(ExternalCarbonFootprintService::toRecord);
    }

    public List<FootprintResultRecord> resultsOf(Long organizationId) {
        return carbonFootprintContextFacade.resultsOf(organizationId).stream()
                .map(ExternalCarbonFootprintService::toRecord).toList();
    }

    private static FootprintResultRecord toRecord(CarbonFootprintContextFacade.FootprintResult r) {
        return new FootprintResultRecord(r.calculationId(), r.period(), r.calculatedAt(), r.totalKgCo2e(),
                r.scope1KgCo2e(), r.scope2KgCo2e(), r.scope3KgCo2e());
    }
}
