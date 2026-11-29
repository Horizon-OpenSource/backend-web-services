package com.horizon.ecotrack.platform.organization.domain.model.commands;

/**
 * Command to delete an organization site.
 *
 * @author Javier Tello Murga
 */
public record DeleteSiteCommand(
        Long organizationId,
        Long siteId
) {
    public DeleteSiteCommand {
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
