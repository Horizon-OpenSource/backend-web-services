package com.horizon.ecotrack.platform.organization;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Organization;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.assemblers.OrganizationPersistenceAssembler;
import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.horizon.ecotrack.platform.iam.infrastructure.security.OrganizationAccessPolicy;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OrganizationPlanTest {
    private Organization organization() {
        return Organization.reconstitute(7L, "Prueba SAC", "Other", "Av. Prueba 100", "", "Lima", "Lima", "15001", "Peru", "prueba@example.com", "999000000", 1);
    }
    @Test void planChangesKeepOrganizationAndSurvivePersistenceMapping() {
        var org = organization();
        assertEquals("basic", org.getPlan());
        org.changePlan("pro").changePlan("enterprise");
        var restored = OrganizationPersistenceAssembler.toDomainFromPersistence(
                OrganizationPersistenceAssembler.toPersistenceFromDomain(org));
        assertEquals(7L, restored.getId());
        assertEquals("Prueba SAC", restored.getName());
        assertEquals("enterprise", restored.getPlan());
        restored.changePlan("basic");
        assertEquals("basic", restored.getPlan());
        assertThrows(IllegalArgumentException.class, () -> restored.changePlan("invalid"));
        assertEquals("basic", restored.getPlan());
    }
    @Test void onlyOwnOrganizationAdminCanChangePlan() {
        var admin = new AccountView(1L, "Admin", "admin@example.com", 7L, Role.ADMIN);
        var analyst = new AccountView(2L, "Analyst", "analyst@example.com", 7L, Role.ENVIRONMENTAL_ANALYST);
        assertTrue(OrganizationAccessPolicy.allows(admin, "PATCH", "/api/v1/organizations/7/plan"));
        assertFalse(OrganizationAccessPolicy.allows(admin, "PATCH", "/api/v1/organizations/8/plan"));
        assertFalse(OrganizationAccessPolicy.allows(analyst, "PATCH", "/api/v1/organizations/7/plan"));
    }
}
