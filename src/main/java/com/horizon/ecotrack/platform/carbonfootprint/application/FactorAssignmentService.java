package com.horizon.ecotrack.platform.carbonfootprint.application;

import com.horizon.ecotrack.platform.carbonfootprint.application.acl.ExternalEmissionsService;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.CarbonRules;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.EmissionFactor;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.EmissionFactorRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FactorAssignmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Selection of the emission factor of each activity data record (US-46). */
@Service
public class FactorAssignmentService {
    private final FactorAssignmentRepository assignments;
    private final EmissionFactorRepository factors;
    private final ExternalEmissionsService emissions;

    public FactorAssignmentService(FactorAssignmentRepository assignments, EmissionFactorRepository factors,
                                   ExternalEmissionsService emissions) {
        this.assignments = assignments;
        this.factors = factors;
        this.emissions = emissions;
    }

    @Transactional(readOnly = true)
    public List<FactorAssignment> list(Long organizationId) {
        return assignments.findAll(validOrganization(organizationId));
    }

    /** Selects or replaces the factor of an activity data record. Only compatible factors are accepted. */
    @Transactional
    public FactorAssignment assign(Long organizationId, String activityDataId, String emissionFactorId) {
        Long validOrganizationId = validOrganization(organizationId);
        var activity = emissions.activityDataById(CarbonRules.text(activityDataId, "activityDataId", 36))
                .filter(found -> found.organizationId().equals(validOrganizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Activity data not found"));
        EmissionFactor factor = factors.findById(CarbonRules.text(emissionFactorId, "emissionFactorId", 36))
                .orElseThrow(() -> new ResourceNotFoundException("Emission factor not found"));
        if (!factor.isCompatibleWith(activity.scope(), activity.unit())) {
            throw new IllegalArgumentException("factor '" + factor.getName() + "' (" + factor.getScope() + ", "
                    + factor.getUnit() + ") is not compatible with the activity data (" + activity.scope() + ", "
                    + activity.unit() + ")");
        }
        FactorAssignment assignment = assignments.findByActivityDataId(activity.activityDataId())
                .map(existing -> { existing.changeFactor(factor); return existing; })
                .orElseGet(() -> new FactorAssignment(validOrganizationId, activity.activityDataId(), factor));
        return assignments.save(assignment);
    }

    @Transactional
    public void unassign(Long organizationId, String activityDataId) {
        FactorAssignment assignment = assignments.findByActivityDataId(activityDataId)
                .filter(found -> found.belongsTo(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Factor assignment not found"));
        assignments.delete(assignment);
    }

    private static Long validOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("organizationId must be a positive number");
        }
        return organizationId;
    }
}
