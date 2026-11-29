package com.horizon.ecotrack.platform.carbonfootprint.infrastructure.persistence;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FactorAssignmentRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaFactorAssignmentRepository implements FactorAssignmentRepository {
    private final SpringDataFactorAssignmentRepository data;
    JpaFactorAssignmentRepository(SpringDataFactorAssignmentRepository data) { this.data = data; }
    @Override public Optional<FactorAssignment> findByActivityDataId(String activityDataId) { return data.findByActivityDataId(activityDataId); }
    @Override public List<FactorAssignment> findAll(Long organizationId) { return data.findByOrganizationId(organizationId); }
    @Override public boolean existsForFactor(String emissionFactorId) { return data.existsByEmissionFactorId(emissionFactorId); }
    @Override public FactorAssignment save(FactorAssignment assignment) { return data.save(assignment); }
    @Override public void delete(FactorAssignment assignment) { data.delete(assignment); }
}
