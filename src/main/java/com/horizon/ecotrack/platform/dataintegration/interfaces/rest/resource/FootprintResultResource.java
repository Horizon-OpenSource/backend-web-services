package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalCarbonFootprintService.FootprintResultRecord;
import java.math.BigDecimal;
import java.time.Instant;

/** Official carbon footprint result of one period. Every value is in kgCO2e. */
public record FootprintResultResource(String calculationId, String period, Instant calculatedAt, String unit,
                                      BigDecimal totalEmissions, BigDecimal scope1Emissions, BigDecimal scope2Emissions,
                                      BigDecimal scope3Emissions) {
    public static FootprintResultResource from(FootprintResultRecord r) {
        return new FootprintResultResource(r.calculationId(), r.period(), r.calculatedAt(), "kgCO2e", r.totalKgCo2e(),
                r.scope1KgCo2e(), r.scope2KgCo2e(), r.scope3KgCo2e());
    }
}
