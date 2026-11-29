package com.horizon.ecotrack.platform.goals.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/**
 * Aggregate root of Goals and Reduction Plans: an emissions reduction goal of an organization,
 * with the reduction plans and environmental initiatives that support it.
 */
@Entity
@Table(name = "reduction_goals")
public class ReductionGoal {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;
    @Column(nullable = false, length = 120)
    private String name;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalIndicator indicator;
    @Embedded
    private GoalTarget target;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GoalStatus status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "goal", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("createdAt")
    private List<ReductionPlan> plans = new ArrayList<>();

    protected ReductionGoal() {}

    public ReductionGoal(Long organizationId, String name, GoalIndicator indicator, GoalTarget target) {
        this.id = UUID.randomUUID().toString();
        this.organizationId = GoalRules.positiveId(organizationId, "organizationId");
        this.status = GoalStatus.ACTIVE;
        this.createdAt = Instant.now();
        edit(name, indicator, target);
    }

    /** US-23: replaces the editable data; the organization and the status do not change. */
    public void edit(String name, GoalIndicator indicator, GoalTarget target) {
        this.name = GoalRules.text(name, "name", 120);
        this.indicator = GoalRules.required(indicator, "indicator");
        this.target = GoalRules.required(target, "target");
    }

    /** US-24 */
    public void updateStatus(GoalStatus status) {
        this.status = GoalRules.required(status, "status");
    }

    /** US-38 */
    public ReductionPlan createReductionPlan(String name, String description, String responsible) {
        ReductionPlan plan = new ReductionPlan(this, name, description, responsible);
        plans.add(plan);
        return plan;
    }

    public ReductionPlan plan(String planId) {
        return plans.stream().filter(plan -> plan.getId().equals(planId)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Reduction plan not found"));
    }

    public boolean hasPlan(String planId) {
        return plans.stream().anyMatch(plan -> plan.getId().equals(planId));
    }

    public void removePlan(String planId) {
        plans.remove(plan(planId));
    }

    /** US-40: progress with the latest emissions of the goal indicator. */
    public GoalProgress progress(String period, BigDecimal currentEmissions) {
        return GoalProgress.of(target, period, GoalRules.amount(currentEmissions, "currentEmissions", true));
    }

    public boolean belongsTo(Long organizationId) { return this.organizationId.equals(organizationId); }

    public String getId() { return id; }
    public Long getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public GoalIndicator getIndicator() { return indicator; }
    public GoalTarget getTarget() { return target; }
    public GoalStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public List<ReductionPlan> getPlans() { return Collections.unmodifiableList(plans); }
}
