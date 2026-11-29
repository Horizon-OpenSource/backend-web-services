package com.horizon.ecotrack.platform.organization.domain.model.commands;

public record DeleteBusinessUnitCommand(
        Long organizationId,
        Long businessUnitId
) {
}
