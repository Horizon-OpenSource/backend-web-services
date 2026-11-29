package com.horizon.ecotrack.platform.goals.application.acl;

import com.horizon.ecotrack.platform.goals.application.ReductionGoalService;
import com.horizon.ecotrack.platform.goals.interfaces.acl.GoalsContextFacade;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implements the Goals and Reduction Plans facade using its own application service. */
@Service
public class GoalsContextFacadeImpl implements GoalsContextFacade {

    private final ReductionGoalService goalService;

    public GoalsContextFacadeImpl(ReductionGoalService goalService) {
        this.goalService = goalService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<GoalSummary> goalsOf(Long organizationId) {
        return goalService.list(organizationId).stream().map(item -> {
            var goal = item.goal();
            var target = goal.getTarget();
            return new GoalSummary(goal.getId(), goal.getName(), goal.getIndicator().name(), goal.getStatus().name(),
                    target.getBaselineValue(), target.getTargetValue(), target.getTargetDate(),
                    item.progress() == null ? null : item.progress().percentage());
        }).toList();
    }
}
