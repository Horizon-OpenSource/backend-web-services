package com.horizon.ecotrack.platform.organization.domain.model.queries;

public record GetBusinessUnitByIdQuery(
        Long organizationId,
        Long businessUnitId
) {
}
