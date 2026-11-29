package com.horizon.ecotrack.platform.organization.domain.repositories;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;

import java.util.List;
import java.util.Optional;

/**
 * Repository port for the Site aggregate.
 *
 * @author Javier Tello Murga
 */
public interface SiteRepository {

    Site save(Site site);

    Optional<Site> findById(Long id);

    List<Site> findAllByOrganizationId(Long organizationId);

    void deleteById(Long id);
}
