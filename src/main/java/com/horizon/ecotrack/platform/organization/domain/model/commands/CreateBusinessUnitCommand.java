package com.horizon.ecotrack.platform.organization.domain.model.commands;

public record CreateBusinessUnitCommand(
        Long organizationId,
        Long siteId,
        String name,
        String code,
        String responsible,
        String description,
        boolean active
) {
}
