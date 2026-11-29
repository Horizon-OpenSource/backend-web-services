package com.horizon.ecotrack.platform.organization.application.internal.commandservices;

import com.horizon.ecotrack.platform.organization.application.commandservices.SiteCommandService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.SiteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

import com.horizon.ecotrack.platform.organization.application.internal.services.OrganizationActivityService;
/**
 * Handles write operations for organization sites.
 *
 * @author Javier Tello Murga
 */
@Service
public class SiteCommandServiceImpl implements SiteCommandService {

    private final SiteRepository siteRepository;

    private final OrganizationRepository organizationRepository;

    private final OrganizationActivityService activityService;

    public SiteCommandServiceImpl(
            SiteRepository siteRepository,
            OrganizationRepository organizationRepository,
            OrganizationActivityService activityService
    ) {
        this.siteRepository = siteRepository;
        this.organizationRepository = organizationRepository;
        this.activityService = activityService;
    }

    @Override
    @Transactional
    public Site handle(CreateSiteCommand command) {

        validateOrganization(command.organizationId());

        var site = new Site(
                command.organizationId(),
                command.name(),
                command.location(),
                command.active()
        );

        var saved = siteRepository.save(site);

        activityService.register(
                saved.getOrganizationId(),
                "SITE_CREATED",
                "Added new site: " + saved.getName()
        );

        return saved;
    }

    @Override
    @Transactional
    public Site handle(UpdateSiteCommand command) {

        var site = findOwnedSite(
                command.organizationId(),
                command.siteId()
        );

        site.updateInformation(
                command.name(),
                command.location(),
                command.active()
        );

        var saved = siteRepository.save(site);

        activityService.register(
                saved.getOrganizationId(),
                "SITE_UPDATED",
                "Updated site: " + saved.getName()
        );

        return saved;
    }

    @Override
    @Transactional
    public void handle(DeleteSiteCommand command) {

        var site = findOwnedSite(
                command.organizationId(),
                command.siteId()
        );

        if (site.getAssignedUsers() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete a site with assigned users"
            );
        }

        // Deletion remains restricted until all dependent
        // business units and emission records can be checked.
        throw new IllegalArgumentException(
                "Site deletion is temporarily restricted"
        );
    }

    private void validateOrganization(Long organizationId) {

        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Organization not found: " + organizationId
                ));
    }

    private Site findOwnedSite(
            Long organizationId,
            Long siteId
    ) {
        validateOrganization(organizationId);

        return siteRepository.findById(siteId)
                .filter(site ->
                        organizationId.equals(site.getOrganizationId())
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Site not found: " + siteId
                ));
    }
}
