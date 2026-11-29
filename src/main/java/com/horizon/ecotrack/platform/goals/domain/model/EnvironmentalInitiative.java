package com.horizon.ecotrack.platform.goals.domain.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Concrete action of a reduction plan (US-39). It belongs to the ReductionGoal aggregate. */
@Entity
@Table(name = "environmental_initiatives")
public class EnvironmentalInitiative {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "reduction_plan_id", nullable = false, foreignKey = @ForeignKey(name = "fk_initiative_plan"))
    private ReductionPlan plan;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(length = 500)
    private String description;
    @Column(name = "expected_reduction_kg_co2e", precision = 20, scale = 6)
    private BigDecimal expectedReduction;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InitiativeStatus status;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected EnvironmentalInitiative() {}

    EnvironmentalInitiative(ReductionPlan plan, String name, String description, BigDecimal expectedReduction) {
        this.id = UUID.randomUUID().toString();
        this.plan = plan;
        this.name = GoalRules.text(name, "name", 120);
        this.description = GoalRules.optionalText(description, "description", 500);
        this.expectedReduction = expectedReduction == null ? null
                : GoalRules.amount(expectedReduction, "expectedReduction", false);
        this.status = InitiativeStatus.PLANNED;
        this.createdAt = Instant.now();
    }

    public void updateStatus(InitiativeStatus status) {
        this.status = GoalRules.required(status, "status");
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getExpectedReduction() { return expectedReduction; }
    public InitiativeStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
