package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.BusinessUnitPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusinessUnitPersistenceRepository
        extends JpaRepository<BusinessUnitPersistenceEntity, Long> {

    List<BusinessUnitPersistenceEntity>
    findAllByOrganizationId(Long organizationId);

    boolean existsBySiteId(Long siteId);
}
