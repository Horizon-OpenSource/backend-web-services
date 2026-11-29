package com.horizon.ecotrack.platform.organization.domain.model.queries;

/**
 * Query to retrieve all sites belonging to an organization.
 *
 * @author Javier Tello Murga
 */
public record GetSitesByOrganizationIdQuery(
        Long organizationId
) {
    public GetSitesByOrganizationIdQuery {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }
    }
}
