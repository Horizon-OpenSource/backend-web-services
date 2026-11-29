package com.horizon.ecotrack.platform.carbonfootprint.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Emission factor selected for one activity data record of an organization (US-46).
 * The activity data belongs to Emissions Management; this aggregate only keeps its id.
 */
@Entity
@Table(name = "factor_assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_assignment_activity", columnNames = "activity_data_id"))
public class FactorAssignment {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;
    @Column(name = "activity_data_id", nullable = false, length = 36, updatable = false)
    private String activityDataId;
    @Column(name = "emission_factor_id", nullable = false, length = 36)
    private String emissionFactorId;
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    protected FactorAssignment() {}

    public FactorAssignment(Long organizationId, String activityDataId, EmissionFactor factor) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("organizationId must be a positive number");
        }
        this.id = UUID.randomUUID().toString();
        this.organizationId = organizationId;
        this.activityDataId = CarbonRules.text(activityDataId, "activityDataId", 36);
        changeFactor(factor);
    }

    public void changeFactor(EmissionFactor factor) {
        this.emissionFactorId = CarbonRules.required(factor, "emissionFactorId").getId();
        this.assignedAt = Instant.now();
    }

    public boolean belongsTo(Long organizationId) { return this.organizationId.equals(organizationId); }

    public String getId() { return id; }
    public Long getOrganizationId() { return organizationId; }
    public String getActivityDataId() { return activityDataId; }
    public String getEmissionFactorId() { return emissionFactorId; }
    public Instant getAssignedAt() { return assignedAt; }
}
