package com.horizon.ecotrack.platform.organization.application.internal.queryservices;

import com.horizon.ecotrack.platform.organization.application.queryservices.SiteQueryService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSitesByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSiteByIdQuery;
import com.horizon.ecotrack.platform.organization.domain.repositories.SiteRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

/**
 * Handles read operations for organization sites.
 *
 * @author Javier Tello Murga
 */
@Service
@Transactional(readOnly = true)
public class SiteQueryServiceImpl implements SiteQueryService {

    private final SiteRepository siteRepository;

    private final OrganizationRepository organizationRepository;

    public SiteQueryServiceImpl(
            SiteRepository siteRepository,
            OrganizationRepository organizationRepository
    ) {
        this.siteRepository = siteRepository;
        this.organizationRepository = organizationRepository;
    }

    @Override
    public List<Site> handle(
            GetSitesByOrganizationIdQuery query
    ) {
        organizationRepository.findById(query.organizationId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Organization not found: " +
                                query.organizationId()
                ));

        return siteRepository.findAllByOrganizationId(
                query.organizationId()
        );
    }

    @Override
    public Optional<Site> handle(GetSiteByIdQuery query) {

        return siteRepository.findById(query.siteId())
                .filter(site ->
                        query.organizationId().equals(
                                site.getOrganizationId()
                        )
                );
    }
}
