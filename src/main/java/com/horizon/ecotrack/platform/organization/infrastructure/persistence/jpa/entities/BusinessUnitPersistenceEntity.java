package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

/**
 * JPA persistence entity for business units.
 */
@Entity
@Table(
        name = "business_units",
        indexes = {
                @Index(
                        name = "idx_business_units_organization",
                        columnList = "organization_id"
                ),
                @Index(
                        name = "idx_business_units_site",
                        columnList = "site_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class BusinessUnitPersistenceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_id", nullable = false)
    private Long organizationId;

    @Column(name = "site_id", nullable = false)
    private Long siteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "site_id",
            insertable = false,
            updatable = false
    )
    private SitePersistenceEntity site;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 50)
    private String code;

    @Column(nullable = false, length = 150)
    private String responsible;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false)
    private int emissionSourceCount;
}
