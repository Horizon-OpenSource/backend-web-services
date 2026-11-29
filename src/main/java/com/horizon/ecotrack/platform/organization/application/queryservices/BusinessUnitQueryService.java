package com.horizon.ecotrack.platform.organization.application.queryservices;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitsByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitByIdQuery;

import java.util.List;
import java.util.Optional;

public interface BusinessUnitQueryService {

    List<BusinessUnit> handle(
            GetBusinessUnitsByOrganizationIdQuery query
    );

    Optional<BusinessUnit> handle(
            GetBusinessUnitByIdQuery query
    );
}
