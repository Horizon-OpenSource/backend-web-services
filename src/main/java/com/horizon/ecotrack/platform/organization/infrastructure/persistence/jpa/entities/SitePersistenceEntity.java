package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA persistence entity for organization sites.
 *
 * @author Javier Tello Murga
 */
@Entity
@Table(
        name = "sites",
        indexes = {
                @Index(
                        name = "idx_sites_organization_id",
                        columnList = "organization_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class SitePersistenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 255)
    private String location;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private int assignedUsers;
}
