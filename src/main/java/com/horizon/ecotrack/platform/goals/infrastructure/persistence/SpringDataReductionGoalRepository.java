package com.horizon.ecotrack.platform.goals.infrastructure.persistence;

import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataReductionGoalRepository extends JpaRepository<ReductionGoal, String> {
    List<ReductionGoal> findByOrganizationIdOrderByCreatedAt(Long organizationId);
}
