package com.horizon.ecotrack.platform.carbonfootprint.infrastructure.persistence;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataFactorAssignmentRepository extends JpaRepository<FactorAssignment, String> {
    Optional<FactorAssignment> findByActivityDataId(String activityDataId);
    List<FactorAssignment> findByOrganizationId(Long organizationId);
    boolean existsByEmissionFactorId(String emissionFactorId);
}
