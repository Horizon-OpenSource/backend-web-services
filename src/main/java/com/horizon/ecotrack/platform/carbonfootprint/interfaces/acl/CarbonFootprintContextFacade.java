package com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Published contract of the Carbon Footprint Calculation bounded context.
 * Analytics &amp; Reports and Goals &amp; Reduction Plans read the official results through it,
 * without accessing the Carbon Footprint Calculation repositories.
 */
public interface CarbonFootprintContextFacade {

    /** Latest result of one reporting period (YYYY-MM), if it was calculated. */
    Optional<FootprintResult> resultOf(Long organizationId, String period);

    /** Latest result of every calculated period, most recent period first. */
    List<FootprintResult> resultsOf(Long organizationId);

    /** Official result of a period, in kgCO2e. */
    record FootprintResult(String calculationId, Long organizationId, String period, Instant calculatedAt,
                           BigDecimal totalKgCo2e, BigDecimal scope1KgCo2e, BigDecimal scope2KgCo2e,
                           BigDecimal scope3KgCo2e) {}
}
