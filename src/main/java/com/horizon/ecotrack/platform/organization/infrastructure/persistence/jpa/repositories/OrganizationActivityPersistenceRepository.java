package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.OrganizationActivityPersistenceEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationActivityPersistenceRepository
        extends JpaRepository<
        OrganizationActivityPersistenceEntity, Long> {

    List<OrganizationActivityPersistenceEntity>
    findAllByOrganizationIdOrderByOccurredAtDesc(
            Long organizationId
    );
}
