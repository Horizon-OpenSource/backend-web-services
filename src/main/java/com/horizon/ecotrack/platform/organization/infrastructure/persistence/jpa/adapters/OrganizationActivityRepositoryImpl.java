package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.adapters;

import com.horizon.ecotrack.platform.organization.domain.model.entities.OrganizationActivity;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationActivityRepository;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.OrganizationActivityPersistenceEntity;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories.OrganizationActivityPersistenceRepository;

import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrganizationActivityRepositoryImpl
        implements OrganizationActivityRepository {

    private final OrganizationActivityPersistenceRepository repository;

    public OrganizationActivityRepositoryImpl(
            OrganizationActivityPersistenceRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public OrganizationActivity save(
            OrganizationActivity activity
    ) {

        var entity =
                new OrganizationActivityPersistenceEntity();

        entity.setOrganizationId(
                activity.organizationId()
        );

        entity.setType(activity.type());
        entity.setDescription(activity.description());
        entity.setOccurredAt(activity.occurredAt());

        return toDomain(repository.save(entity));
    }

    @Override
    public List<OrganizationActivity> findAllByOrganizationId(
            Long organizationId
    ) {
        return repository
                .findAllByOrganizationIdOrderByOccurredAtDesc(
                        organizationId
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private OrganizationActivity toDomain(
            OrganizationActivityPersistenceEntity entity
    ) {
        return new OrganizationActivity(
                entity.getId(),
                entity.getOrganizationId(),
                entity.getType(),
                entity.getDescription(),
                entity.getOccurredAt()
        );
    }
}
