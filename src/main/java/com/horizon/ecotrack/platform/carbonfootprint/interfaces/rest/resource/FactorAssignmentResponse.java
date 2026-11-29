package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import java.time.Instant;

public record FactorAssignmentResponse(String id, Long organizationId, String activityDataId, String emissionFactorId,
                                       Instant assignedAt) {
    public static FactorAssignmentResponse from(FactorAssignment assignment) {
        return new FactorAssignmentResponse(assignment.getId(), assignment.getOrganizationId(),
                assignment.getActivityDataId(), assignment.getEmissionFactorId(), assignment.getAssignedAt());
    }
}
