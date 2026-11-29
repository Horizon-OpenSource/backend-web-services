package com.horizon.ecotrack.platform.carbonfootprint.application.integration;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintCalculation;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FootprintCalculationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Provides calculated footprint results to other bounded contexts.
 *
 * @author Javier Tello Murga
 */
@Service("carbonFootprintResultsQueryService")
@Transactional(readOnly = true)
public class FootprintResultsQueryService {

    private final FootprintCalculationRepository repository;

    public FootprintResultsQueryService(
            FootprintCalculationRepository repository
    ) {
        this.repository = repository;
    }

    public List<PeriodScopeResult> findLatestResults(
            Long organizationId
    ) {

        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }

        Map<String, FootprintCalculation> latestByPeriod =
                new LinkedHashMap<>();

        repository.findAll(
                String.valueOf(organizationId),
                null
        ).forEach(calculation ->
                latestByPeriod.putIfAbsent(
                        calculation.getPeriod().value(),
                        calculation
                )
        );

        return latestByPeriod.values()
                .stream()
                .flatMap(calculation ->
                        calculation.resultsByScope()
                                .stream()
                                .filter(result ->
                                        result.records() > 0
                                )
                                .map(result ->
                                        new PeriodScopeResult(
                                                calculation.getPeriod().value(),
                                                result.scope().name(),
                                                result.total().kgCo2e(),
                                                result.records()
                                        )
                                )
                )
                .toList();
    }

    public record PeriodScopeResult(
            String period,
            String scope,
            BigDecimal kilogramsCo2e,
            int records
    ) {
    }
}
