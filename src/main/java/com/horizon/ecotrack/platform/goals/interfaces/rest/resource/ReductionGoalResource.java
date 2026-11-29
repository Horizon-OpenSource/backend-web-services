package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import com.horizon.ecotrack.platform.goals.application.GoalWithProgress;
import com.horizon.ecotrack.platform.goals.domain.model.GoalTarget;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** @param progress null when the organization has no calculated footprint yet */
public record ReductionGoalResource(String id, Long organizationId, String name, String indicator,
                                    BigDecimal baselineValue, BigDecimal targetValue, String unit, LocalDate targetDate,
                                    String status, ProgressResource progress, List<ReductionPlanResource> plans,
                                    Instant createdAt) {

    public static ReductionGoalResource from(GoalWithProgress item) {
        var goal = item.goal();
        var target = goal.getTarget();
        var progress = item.progress() == null ? null : new ProgressResource(item.progress().period(),
                item.progress().currentValue(), item.progress().percentage());
        var plans = goal.getPlans().stream().map(plan -> new ReductionPlanResource(plan.getId(), plan.getName(),
                plan.getDescription(), plan.getResponsible(), plan.completionPercentage(),
                plan.getInitiatives().stream().map(initiative -> new EnvironmentalInitiativeResource(initiative.getId(),
                        initiative.getName(), initiative.getDescription(), initiative.getExpectedReduction(),
                        initiative.getStatus().name())).toList())).toList();
        return new ReductionGoalResource(goal.getId(), goal.getOrganizationId(), goal.getName(), goal.getIndicator().name(),
                target.getBaselineValue(), target.getTargetValue(), GoalTarget.UNIT, target.getTargetDate(),
                goal.getStatus().name(), progress, plans, goal.getCreatedAt());
    }
}
