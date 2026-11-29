package com.horizon.ecotrack.platform.dataintegration.application.acl;

import com.horizon.ecotrack.platform.dataintegration.application.ResourceNotFoundException;
import com.horizon.ecotrack.platform.organization.interfaces.acl.OrganizationsContextFacade;
import org.springframework.stereotype.Service;

/** Anti-corruption layer between Data Integration and Organization Management. */
@Service("dataIntegrationExternalOrganizationService")
public class ExternalOrganizationService {

    private final OrganizationsContextFacade organizationsContextFacade;

    public ExternalOrganizationService(OrganizationsContextFacade organizationsContextFacade) {
        this.organizationsContextFacade = organizationsContextFacade;
    }

    /** Throws {@link ResourceNotFoundException} when the organization is not registered. */
    public void ensureOrganizationExists(Long organizationId) {
        if (organizationId == null || !organizationsContextFacade.existsOrganizationById(organizationId)) {
            throw new ResourceNotFoundException("Organization not found");
        }
    }
}
