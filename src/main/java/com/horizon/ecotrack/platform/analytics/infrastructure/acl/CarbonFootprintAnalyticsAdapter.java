package com.horizon.ecotrack.platform.analytics.infrastructure.acl;

import com.horizon.ecotrack.platform.analytics.domain.model.Co2eTonnes;
import com.horizon.ecotrack.platform.analytics.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.analytics.domain.model.EnvironmentalIndicator;
import com.horizon.ecotrack.platform.analytics.domain.model.ReportingPeriod;
import com.horizon.ecotrack.platform.analytics.domain.repository.EnvironmentalIndicatorReader;

import com.horizon.ecotrack.platform.carbonfootprint.application.integration.FootprintResultsQueryService;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * Anti-corruption layer between Analytics and Carbon Footprint.
 *
 * @author Javier Tello Murga
 */
@Component
@Primary
public class CarbonFootprintAnalyticsAdapter
        implements EnvironmentalIndicatorReader {

    private final FootprintResultsQueryService footprintResults;

    public CarbonFootprintAnalyticsAdapter(
            FootprintResultsQueryService footprintResults
    ) {
        this.footprintResults = footprintResults;
    }

    @Override
    public List<EnvironmentalIndicator> findByOrganizationId(
            Long organizationId
    ) {

        return footprintResults
                .findLatestResults(organizationId)
                .stream()
                .map(result ->
                        new EnvironmentalIndicator(
                                organizationId,

                                EmissionScope.valueOf(
                                        result.scope()
                                ),

                                ReportingPeriod.of(
                                        result.period()
                                ),

                                new Co2eTonnes(
                                        result.kilogramsCo2e()
                                                .movePointLeft(3)
                                )
                        )
                )
                .sorted(
                        Comparator
                                .comparing(
                                        EnvironmentalIndicator::getPeriod
                                )
                                .thenComparing(
                                        EnvironmentalIndicator::getType
                                )
                )
                .toList();
    }
}
