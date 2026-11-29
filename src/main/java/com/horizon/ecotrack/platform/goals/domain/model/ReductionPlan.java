package com.horizon.ecotrack.platform.goals.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

/** Plan of actions to reach a reduction goal (US-38). It belongs to the ReductionGoal aggregate. */
@Entity
@Table(name = "reduction_plans")
public class ReductionPlan {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "reduction_goal_id", nullable = false, foreignKey = @ForeignKey(name = "fk_plan_goal"))
    private ReductionGoal goal;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(length = 500)
    private String description;
    @Column(length = 120)
    private String responsible;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("createdAt")
    private List<EnvironmentalInitiative> initiatives = new ArrayList<>();

    protected ReductionPlan() {}

    ReductionPlan(ReductionGoal goal, String name, String description, String responsible) {
        this.id = UUID.randomUUID().toString();
        this.goal = goal;
        this.name = GoalRules.text(name, "name", 120);
        this.description = GoalRules.optionalText(description, "description", 500);
        this.responsible = GoalRules.optionalText(responsible, "responsible", 120);
        this.createdAt = Instant.now();
    }

    /** US-39 */
    public EnvironmentalInitiative registerInitiative(String name, String description, BigDecimal expectedReduction) {
        EnvironmentalInitiative initiative = new EnvironmentalInitiative(this, name, description, expectedReduction);
        initiatives.add(initiative);
        return initiative;
    }

    public EnvironmentalInitiative initiative(String initiativeId) {
        return initiatives.stream().filter(item -> item.getId().equals(initiativeId)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Environmental initiative not found"));
    }

    public boolean hasInitiative(String initiativeId) {
        return initiatives.stream().anyMatch(item -> item.getId().equals(initiativeId));
    }

    public void removeInitiative(String initiativeId) {
        initiatives.remove(initiative(initiativeId));
    }

    /** US-40: share of completed initiatives, or null when the plan has no initiatives yet. */
    public BigDecimal completionPercentage() {
        if (initiatives.isEmpty()) return null;
        long completed = initiatives.stream().filter(item -> item.getStatus() == InitiativeStatus.COMPLETED).count();
        return BigDecimal.valueOf(completed * 100L).divide(BigDecimal.valueOf(initiatives.size()), 1, RoundingMode.HALF_UP);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getResponsible() { return responsible; }
    public Instant getCreatedAt() { return createdAt; }
    public List<EnvironmentalInitiative> getInitiatives() { return Collections.unmodifiableList(initiatives); }
}
