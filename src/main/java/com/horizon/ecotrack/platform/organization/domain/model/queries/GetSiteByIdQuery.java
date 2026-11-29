package com.horizon.ecotrack.platform.organization.domain.model.queries;

/**
 * Query to retrieve a site belonging to an organization.
 *
 * @author Javier Tello Murga
 */
public record GetSiteByIdQuery(
        Long organizationId,
        Long siteId
) {
    public GetSiteByIdQuery {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }

        if (siteId == null || siteId <= 0) {
            throw new IllegalArgumentException(
                    "A valid site ID is required"
            );
        }
    }
}
