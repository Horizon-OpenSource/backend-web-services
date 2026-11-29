package com.horizon.ecotrack.platform.goals.infrastructure.persistence;

import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import com.horizon.ecotrack.platform.goals.domain.repository.ReductionGoalRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaReductionGoalRepository implements ReductionGoalRepository {
    private final SpringDataReductionGoalRepository data;
    JpaReductionGoalRepository(SpringDataReductionGoalRepository data) { this.data = data; }
    @Override public Optional<ReductionGoal> findById(String id) { return data.findById(id); }
    @Override public List<ReductionGoal> findAll(Long organizationId) { return data.findByOrganizationIdOrderByCreatedAt(organizationId); }
    @Override public ReductionGoal save(ReductionGoal goal) { return data.save(goal); }
    @Override public void delete(ReductionGoal goal) { data.delete(goal); }
}
