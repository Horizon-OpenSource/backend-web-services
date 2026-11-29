package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.SitePersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for organization sites.
 *
 * @author Javier Tello Murga
 */
public interface SitePersistenceRepository
        extends JpaRepository<SitePersistenceEntity, Long> {

    List<SitePersistenceEntity> findAllByOrganizationId(
            Long organizationId
    );
}
