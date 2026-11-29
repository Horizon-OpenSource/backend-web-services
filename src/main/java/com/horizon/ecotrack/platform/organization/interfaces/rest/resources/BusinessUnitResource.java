package com.horizon.ecotrack.platform.organization.interfaces.rest.resources;

public record BusinessUnitResource(
        Long id,
        Long organizationId,
        Long siteId,
        String name,
        String code,
        String responsible,
        String description,
        boolean active,
        int emissionSourceCount
) {
}
