package com.horizon.ecotrack.platform.carbonfootprint.domain.repository;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import java.util.List;
import java.util.Optional;

/** Persistence port for the emission factor selected for each activity data record. */
public interface FactorAssignmentRepository {
    Optional<FactorAssignment> findByActivityDataId(String activityDataId);
    List<FactorAssignment> findAll(Long organizationId);
    boolean existsForFactor(String emissionFactorId);
    FactorAssignment save(FactorAssignment assignment);
    void delete(FactorAssignment assignment);
}
