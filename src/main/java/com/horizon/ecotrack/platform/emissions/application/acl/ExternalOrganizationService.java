package com.horizon.ecotrack.platform.emissions.application.acl;

import com.horizon.ecotrack.platform.emissions.application.ResourceNotFoundException;
import com.horizon.ecotrack.platform.organization.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer between Emissions Management and Organization Management.
 * Emissions only depends on the published facade of the organization context.
 */
@Service
public class ExternalOrganizationService {

    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalOrganizationService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** Throws {@link ResourceNotFoundException} when the organization is not registered. */
    public void ensureOrganizationExists(Long organizationId) {
        if (!organizationsContextFacade.existsOrganizationById(organizationId)) {
            throw new ResourceNotFoundException("Organization not found");
        }
    }
}
