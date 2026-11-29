package com.horizon.ecotrack.platform.dataintegration.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalCarbonFootprintService.FootprintResultRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FootprintResultsQueryServiceTest {
    private InMemoryDataIntegration.Context context;

    @BeforeEach
    void setUp() { context = new InMemoryDataIntegration.Context(); }

    @Test
    void returnsOnlyTheResultsOfTheOrganizationOfTheKey() {
        var organization1 = context.apiKeys.issue(1L, "BI tool").apiKey();
        var organization2 = context.apiKeys.issue(2L, "ERP").apiKey();

        assertThat(context.footprintResults.resultsOf(organization1)).extracting(FootprintResultRecord::period)
                .containsExactly("2026-10", "2026-09");
        assertThat(context.footprintResults.resultsOf(organization2)).hasSize(1);
        assertThat(context.footprintResults.resultOf(organization1, "2026-09").totalKgCo2e()).isEqualByComparingTo("1500");
        assertThat(context.footprintResults.resultOf(organization2, "2026-10").totalKgCo2e()).isEqualByComparingTo("999");
    }

    @Test
    void reportsWhenThePeriodHasNoResults() {
        var apiKey = context.apiKeys.issue(1L, "BI tool").apiKey();

        assertThatThrownBy(() -> context.footprintResults.resultOf(apiKey, "2026-01"))
                .isInstanceOf(ResourceNotFoundException.class).hasMessageContaining("no carbon footprint results");
        assertThatThrownBy(() -> context.footprintResults.resultOf(apiKey, "2026-1"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
