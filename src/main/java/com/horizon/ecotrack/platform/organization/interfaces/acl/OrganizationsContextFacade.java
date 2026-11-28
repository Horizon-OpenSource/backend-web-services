package com.horizon.ecotrack.platform.organization.interfaces.acl;

/**
 * Published contract of the Organization Management bounded context.
 * Other bounded contexts use it to validate organizations without
 * accessing Organization Management repositories directly.
 */
public interface OrganizationsContextFacade {

    /**
     * Checks whether an organization is registered.
     *
     * @param organizationId the organization identifier
     * @return true when the organization exists
     */
    boolean existsOrganizationById(Long organizationId);
}
