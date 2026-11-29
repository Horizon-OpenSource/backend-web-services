package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.adapters;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.repositories.BusinessUnitRepository;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.BusinessUnitPersistenceEntity;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories.BusinessUnitPersistenceRepository;

import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories.SitePersistenceRepository;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BusinessUnitRepositoryImpl
        implements BusinessUnitRepository {

    private final BusinessUnitPersistenceRepository repository;
    private final SitePersistenceRepository sitePersistenceRepository;

    public BusinessUnitRepositoryImpl(
            BusinessUnitPersistenceRepository repository,
            SitePersistenceRepository sitePersistenceRepository
    ) {
        this.repository = repository;
        this.sitePersistenceRepository = sitePersistenceRepository;
    }

    @Override
    public BusinessUnit save(BusinessUnit unit) {

        var entity = new BusinessUnitPersistenceEntity();

        entity.setId(unit.getId());
        entity.setOrganizationId(unit.getOrganizationId());
        entity.setSiteId(unit.getSiteId());
        entity.setSite(
                sitePersistenceRepository.getReferenceById(
                        unit.getSiteId()
                )
        );
        entity.setName(unit.getName());
        entity.setCode(unit.getCode());
        entity.setResponsible(unit.getResponsible());
        entity.setDescription(unit.getDescription());
        entity.setActive(unit.isActive());
        entity.setEmissionSourceCount(
                unit.getEmissionSourceCount()
        );

        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<BusinessUnit> findById(Long id) {
        return repository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public List<BusinessUnit> findAllByOrganizationId(
            Long organizationId
    ) {
        return repository
                .findAllByOrganizationId(organizationId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsBySiteId(Long siteId) {
        return repository.existsBySiteId(siteId);
    }

    @Override
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    private BusinessUnit toDomain(
            BusinessUnitPersistenceEntity entity
    ) {
        return BusinessUnit.reconstitute(
                entity.getId(),
                entity.getOrganizationId(),
                entity.getSiteId(),
                entity.getName(),
                entity.getCode(),
                entity.getResponsible(),
                entity.getDescription(),
                entity.isActive(),
                entity.getEmissionSourceCount()
        );
    }
}
