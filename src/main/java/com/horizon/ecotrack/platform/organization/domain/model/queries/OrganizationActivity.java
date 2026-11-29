package com.horizon.ecotrack.platform.organization.domain.model.entities;

import java.time.Instant;

/**
 * Represents an activity performed within an organization.
 */
public record OrganizationActivity(
        Long id,
        Long organizationId,
        String type,
        String description,
        Instant occurredAt
) {
    public OrganizationActivity {

        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                    "Activity type is required"
            );
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Activity description is required"
            );
        }

        if (occurredAt == null) {
            throw new IllegalArgumentException(
                    "Activity date is required"
            );
        }
    }
}
