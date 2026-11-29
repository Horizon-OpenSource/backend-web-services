package com.horizon.ecotrack.platform.goals.application;

import com.horizon.ecotrack.platform.goals.application.acl.ExternalCarbonFootprintService;
import com.horizon.ecotrack.platform.goals.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.goals.domain.model.GoalIndicator;
import com.horizon.ecotrack.platform.goals.domain.model.GoalRules;
import com.horizon.ecotrack.platform.goals.domain.model.GoalStatus;
import com.horizon.ecotrack.platform.goals.domain.model.GoalTarget;
import com.horizon.ecotrack.platform.goals.domain.model.InitiativeStatus;
import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import com.horizon.ecotrack.platform.goals.domain.model.ReductionPlan;
import com.horizon.ecotrack.platform.goals.domain.repository.ReductionGoalRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases of Goals and Reduction Plans: US-21 to US-25 and US-38 to US-40. */
@Service
public class ReductionGoalService {
    private final ReductionGoalRepository goals;
    private final ExternalOrganizationService organizations;
    private final ExternalCarbonFootprintService carbonFootprint;
    private final Clock clock;

    @Autowired
    public ReductionGoalService(ReductionGoalRepository goals, ExternalOrganizationService organizations,
                                ExternalCarbonFootprintService carbonFootprint) {
        this(goals, organizations, carbonFootprint, Clock.systemDefaultZone());
    }

    public ReductionGoalService(ReductionGoalRepository goals, ExternalOrganizationService organizations,
                                ExternalCarbonFootprintService carbonFootprint, Clock clock) {
        this.goals = goals;
        this.organizations = organizations;
        this.carbonFootprint = carbonFootprint;
        this.clock = clock;
    }

    /** US-22 and US-40 */
    @Transactional(readOnly = true)
    public List<GoalWithProgress> list(Long organizationId) {
        return goals.findAll(GoalRules.positiveId(organizationId, "organizationId")).stream()
                .map(this::withProgress).toList();
    }

    @Transactional(readOnly = true)
    public GoalWithProgress get(String goalId) {
        return withProgress(goal(goalId));
    }

    /** US-21 */
    @Transactional
    public GoalWithProgress register(Long organizationId, String name, GoalIndicator indicator, BigDecimal baselineValue,
                                     BigDecimal targetValue, LocalDate targetDate) {
        organizations.ensureOrganizationExists(GoalRules.positiveId(organizationId, "organizationId"));
        ReductionGoal goal = new ReductionGoal(organizationId, name, indicator, target(baselineValue, targetValue, targetDate));
        return withProgress(goals.save(goal));
    }

    /** US-23 */
    @Transactional
    public GoalWithProgress edit(String goalId, String name, GoalIndicator indicator, BigDecimal baselineValue,
                                 BigDecimal targetValue, LocalDate targetDate) {
        ReductionGoal goal = goal(goalId);
        goal.edit(name, indicator, target(baselineValue, targetValue, targetDate));
        return withProgress(goals.save(goal));
    }

    /** US-24 */
    @Transactional
    public GoalWithProgress updateStatus(String goalId, GoalStatus status) {
        ReductionGoal goal = goal(goalId);
        goal.updateStatus(status);
        return withProgress(goals.save(goal));
    }

    /** US-25: the goal is removed with its plans and initiatives. */
    @Transactional
    public void delete(String goalId) {
        goals.delete(goal(goalId));
    }

    /** US-38 */
    @Transactional
    public GoalWithProgress createReductionPlan(String goalId, String name, String description, String responsible) {
        ReductionGoal goal = goal(goalId);
        goal.createReductionPlan(name, description, responsible);
        return withProgress(goals.save(goal));
    }

    @Transactional
    public GoalWithProgress removeReductionPlan(String goalId, String planId) {
        ReductionGoal goal = goal(goalId);
        plan(goal, planId);
        goal.removePlan(planId);
        return withProgress(goals.save(goal));
    }

    /** US-39 */
    @Transactional
    public GoalWithProgress registerInitiative(String goalId, String planId, String name, String description,
                                               BigDecimal expectedReduction) {
        ReductionGoal goal = goal(goalId);
        plan(goal, planId).registerInitiative(name, description, expectedReduction);
        return withProgress(goals.save(goal));
    }

    @Transactional
    public GoalWithProgress updateInitiativeStatus(String goalId, String planId, String initiativeId, InitiativeStatus status) {
        ReductionGoal goal = goal(goalId);
        ReductionPlan plan = plan(goal, planId);
        if (!plan.hasInitiative(initiativeId)) throw new ResourceNotFoundException("Environmental initiative not found");
        plan.initiative(initiativeId).updateStatus(status);
        return withProgress(goals.save(goal));
    }

    @Transactional
    public GoalWithProgress removeInitiative(String goalId, String planId, String initiativeId) {
        ReductionGoal goal = goal(goalId);
        ReductionPlan plan = plan(goal, planId);
        if (!plan.hasInitiative(initiativeId)) throw new ResourceNotFoundException("Environmental initiative not found");
        plan.removeInitiative(initiativeId);
        return withProgress(goals.save(goal));
    }

    private GoalTarget target(BigDecimal baselineValue, BigDecimal targetValue, LocalDate targetDate) {
        GoalTarget target = new GoalTarget(baselineValue, targetValue, targetDate);
        if (!target.getTargetDate().isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("targetDate must be a future date");
        }
        return target;
    }

    private ReductionGoal goal(String goalId) {
        return goals.findById(GoalRules.text(goalId, "goalId", 36))
                .orElseThrow(() -> new ResourceNotFoundException("Reduction goal not found"));
    }

    private static ReductionPlan plan(ReductionGoal goal, String planId) {
        if (planId == null || !goal.hasPlan(planId)) throw new ResourceNotFoundException("Reduction plan not found");
        return goal.plan(planId);
    }

    private GoalWithProgress withProgress(ReductionGoal goal) {
        var progress = carbonFootprint.latestEmissions(goal.getOrganizationId(), goal.getIndicator())
                .map(latest -> goal.progress(latest.period(), latest.kgCo2e()))
                .orElse(null);
        return new GoalWithProgress(goal, progress);
    }
}
