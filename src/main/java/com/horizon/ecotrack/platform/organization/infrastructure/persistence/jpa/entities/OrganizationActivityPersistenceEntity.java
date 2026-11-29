package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(
        name = "organization_activities",
        indexes = {
                @Index(
                        name = "idx_organization_activities_org",
                        columnList = "organization_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class OrganizationActivityPersistenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(nullable = false, length = 80)
    private String type;

    @Column(nullable = false, length = 500)
    private String description;

    @Column(nullable = false)
    private Instant occurredAt;
}
