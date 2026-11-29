package com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.adapters;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.repositories.SiteRepository;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.entities.SitePersistenceEntity;
import com.horizon.ecotrack.platform.organization.infrastructure.persistence.jpa.repositories.SitePersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA adapter for the Site repository port.
 *
 * @author Javier Tello Murga
 */
@Repository
public class SiteRepositoryImpl implements SiteRepository {

    private final SitePersistenceRepository persistenceRepository;

    public SiteRepositoryImpl(
            SitePersistenceRepository persistenceRepository
    ) {
        this.persistenceRepository = persistenceRepository;
    }

    @Override
    public Site save(Site site) {

        var entity = new SitePersistenceEntity();

        entity.setId(site.getId());
        entity.setOrganizationId(site.getOrganizationId());
        entity.setName(site.getName());
        entity.setLocation(site.getLocation());
        entity.setActive(site.isActive());
        entity.setAssignedUsers(site.getAssignedUsers());

        return toDomain(
                persistenceRepository.save(entity)
        );
    }

    @Override
    public Optional<Site> findById(Long id) {
        return persistenceRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public List<Site> findAllByOrganizationId(
            Long organizationId
    ) {
        return persistenceRepository
                .findAllByOrganizationId(organizationId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        persistenceRepository.deleteById(id);
    }

    private Site toDomain(SitePersistenceEntity entity) {

        return Site.reconstitute(
                entity.getId(),
                entity.getOrganizationId(),
                entity.getName(),
                entity.getLocation(),
                entity.isActive(),
                entity.getAssignedUsers()
        );
    }
}
