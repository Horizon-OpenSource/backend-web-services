package com.horizon.ecotrack.platform.emissions.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.emissions.application.acl.EmissionsContextFacadeImpl;
import com.horizon.ecotrack.platform.emissions.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityOrigin;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class EmissionsServicesTest {
    private EmissionSourceService sourceService;
    private ActivityDataService activityService;

    @BeforeEach
    void setUp() {
        var sources = new InMemoryEmissionsRepositories.Sources();
        var activities = new InMemoryEmissionsRepositories.Activities();
        Set<Long> registeredOrganizations = Set.of(1L, 2L);
        var organizations = new ExternalOrganizationService(registeredOrganizations::contains);
        sourceService = new EmissionSourceService(sources, activities, organizations);
        activityService = new ActivityDataService(activities, sources);
    }

    @Test
    void rejectsSourcesOfUnknownOrganizations() {
        assertThatThrownBy(() -> sourceService.create(99L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1))
                .isInstanceOf(ResourceNotFoundException.class).hasMessage("Organization not found");
    }

    @Test
    void filtersByOrganizationScopePeriodAndFacility() {
        var boiler = sourceService.create(1L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1);
        var grid = sourceService.create(1L, "4", "Arequipa Plant", "Grid electricity", "Purchased electricity", EmissionScope.SCOPE_2);
        var otherOrg = sourceService.create(2L, "9", "Cusco Office", "Grid electricity", "Purchased electricity", EmissionScope.SCOPE_2);
        activityService.create(boiler.getId(), "2026-09", new BigDecimal("100"), "m3", ActivityOrigin.MANUAL);
        activityService.create(boiler.getId(), "2026-10", new BigDecimal("110"), "m3", ActivityOrigin.MANUAL);
        activityService.create(grid.getId(), "2026-10", new BigDecimal("5000"), "kWh", ActivityOrigin.CSV);
        activityService.create(otherOrg.getId(), "2026-10", new BigDecimal("700"), "kWh", ActivityOrigin.MANUAL);

        assertThat(sourceService.list(1L, null, null)).hasSize(2);
        assertThat(sourceService.list(1L, EmissionScope.SCOPE_2, null)).extracting("id").containsExactly(grid.getId());
        assertThat(sourceService.list(1L, null, "3")).extracting("id").containsExactly(boiler.getId());

        assertThat(activityService.list(1L, null, null, null)).hasSize(3);
        assertThat(activityService.list(1L, null, "2026-10", null)).hasSize(2);
        assertThat(activityService.list(1L, null, "2026-10", EmissionScope.SCOPE_1)).hasSize(1);
        assertThat(activityService.list(2L, null, null, null)).hasSize(1);
    }

    @Test
    void organizationOfASourceCannotChange() {
        var boiler = sourceService.create(1L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1);
        assertThatThrownBy(() -> sourceService.update(boiler.getId(), 2L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1))
                .isInstanceOf(IllegalArgumentException.class);
        var updated = sourceService.update(boiler.getId(), 1L, "3", "Lima Plant", "LPG boiler", "Combustion", EmissionScope.SCOPE_1);
        assertThat(updated.getName()).isEqualTo("LPG boiler");
    }

    @Test
    void activityCannotMoveToAnotherOrganization() {
        var boiler = sourceService.create(1L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1);
        var otherOrg = sourceService.create(2L, "9", "Cusco Office", "Boiler", "Combustion", EmissionScope.SCOPE_1);
        var data = activityService.create(boiler.getId(), "2026-10", BigDecimal.TEN, "m3", ActivityOrigin.MANUAL);
        assertThatThrownBy(() -> activityService.update(data.getId(), otherOrg.getId(), "2026-10", BigDecimal.TEN, "m3", ActivityOrigin.MANUAL))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sourceWithActivityDataCannotBeDeleted() {
        var boiler = sourceService.create(1L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1);
        var data = activityService.create(boiler.getId(), "2026-10", BigDecimal.TEN, "m3", ActivityOrigin.MANUAL);
        assertThatThrownBy(() -> sourceService.delete(boiler.getId())).isInstanceOf(ResourceConflictException.class);
        activityService.delete(data.getId());
        sourceService.delete(boiler.getId());
        assertThat(sourceService.list(1L, null, null)).isEmpty();
    }

    @Test
    void facadeRegistersImportedActivityDataWithItsOrigin() {
        var facade = new EmissionsContextFacadeImpl(activityService, sourceService);
        var boiler = sourceService.create(1L, "3", "Lima Plant", "Boiler", "Combustion", EmissionScope.SCOPE_1);

        var source = facade.emissionSourceById(boiler.getId()).orElseThrow();
        assertThat(source.organizationId()).isEqualTo(1L);
        assertThat(source.scope()).isEqualTo("SCOPE_1");
        assertThat(facade.emissionSourceById("missing")).isEmpty();

        String id = facade.registerActivityData(boiler.getId(), "2026-10", new BigDecimal("120.5"), "m3", "CSV");
        assertThat(activityService.get(id).getOrigin()).isEqualTo(ActivityOrigin.CSV);
        assertThat(facade.activityDataOf(1L, "2026-10")).hasSize(1);

        assertThatThrownBy(() -> facade.registerActivityData(boiler.getId(), "2026-13", BigDecimal.ONE, "m3", "API"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> facade.registerActivityData("missing", "2026-10", BigDecimal.ONE, "m3", "API"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> facade.registerActivityData(boiler.getId(), "2026-10", BigDecimal.ONE, "m3", "MANUAL"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
