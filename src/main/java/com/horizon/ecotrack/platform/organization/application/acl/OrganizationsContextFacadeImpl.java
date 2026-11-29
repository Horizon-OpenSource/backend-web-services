package com.horizon.ecotrack.platform.organization.application.acl;

import com.horizon.ecotrack.platform.organization.application.queryservices.OrganizationQueryService;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetOrganizationByIdQuery;
import com.horizon.ecotrack.platform.organization.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

/** Implements the Organization Management facade using its own query service. */
@Service
public class OrganizationsContextFacadeImpl implements OrganizationsContextFacade {

    private final OrganizationQueryService organizationQueryService;

    public OrganizationsContextFacadeImpl(OrganizationQueryService organizationQueryService) {
        this.organizationQueryService = organizationQueryService;
    }

    @Override
    public boolean existsOrganizationById(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            return false;
        }
        return organizationQueryService.handle(new GetOrganizationByIdQuery(organizationId)).isPresent();
    }
}
