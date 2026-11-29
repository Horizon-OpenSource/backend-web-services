package com.horizon.ecotrack.platform.organization.domain.model.commands;

public record UpdateBusinessUnitCommand(
        Long organizationId,
        Long businessUnitId,
        Long siteId,
        String name,
        String code,
        String responsible,
        String description,
        boolean active
) {
}
