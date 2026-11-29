package com.horizon.ecotrack.platform.organization.interfaces.rest.resources;

/**
 * Response resource representing an organization site.
 *
 * @author Javier Tello Murga
 */
public record SiteResource(
        Long id,
        Long organizationId,
        String name,
        String location,
        boolean active,
        int assignedUsers
) {
}
