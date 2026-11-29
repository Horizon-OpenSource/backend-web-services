package com.horizon.ecotrack.platform.goals.domain.repository;

import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import java.util.List;
import java.util.Optional;

/** Persistence port for the ReductionGoal aggregate, including its plans and initiatives. */
public interface ReductionGoalRepository {
    Optional<ReductionGoal> findById(String id);
    List<ReductionGoal> findAll(Long organizationId);
    ReductionGoal save(ReductionGoal goal);
    void delete(ReductionGoal goal);
}
