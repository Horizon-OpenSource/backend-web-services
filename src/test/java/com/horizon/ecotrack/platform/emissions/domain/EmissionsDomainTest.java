package com.horizon.ecotrack.platform.emissions.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityOrigin;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionSource;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class EmissionsDomainTest {

    private EmissionSource boiler() {
        return new EmissionSource(1L, "3", "Lima Plant", "Natural gas boiler", "Stationary combustion", EmissionScope.SCOPE_1);
    }

    @Test
    void sourceBelongsToItsOrganization() {
        EmissionSource source = boiler();
        assertThat(source.getId()).isNotBlank();
        assertThat(source.belongsTo(1L)).isTrue();
        assertThat(source.belongsTo(2L)).isFalse();
    }

    @Test
    void sourceRequiresAPositiveOrganization() {
        assertThatThrownBy(() -> new EmissionSource(0L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("organizationId");
        assertThatThrownBy(() -> new EmissionSource(null, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sourceRejectsBlankFieldsAndMissingScope() {
        assertThatThrownBy(() -> new EmissionSource(1L, " ", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("facilityId");
        assertThatThrownBy(() -> new EmissionSource(1L, "3", "Lima Plant", "Boiler", "Combustion", null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("scope");
    }

    @Test
    void activityDataValidatesPeriodAndQuantity() {
        EmissionSource source = boiler();
        ActivityData data = new ActivityData(source, "2026-10", new BigDecimal("120.5"), " m3 ", ActivityOrigin.MANUAL);
        assertThat(data.getUnit()).isEqualTo("m3");

        assertThatThrownBy(() -> new ActivityData(source, "2026-13", BigDecimal.TEN, "m3", ActivityOrigin.MANUAL))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("period");
        assertThatThrownBy(() -> new ActivityData(source, "2026-10", BigDecimal.ZERO, "m3", ActivityOrigin.MANUAL))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("quantity");
        assertThatThrownBy(() -> new ActivityData(source, "2026-10", new BigDecimal("1.1234567"), "m3", ActivityOrigin.CSV))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
