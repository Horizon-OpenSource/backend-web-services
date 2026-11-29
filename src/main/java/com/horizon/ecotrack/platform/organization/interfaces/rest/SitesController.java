package com.horizon.ecotrack.platform.organization.interfaces.rest;

import com.horizon.ecotrack.platform.organization.application.commandservices.SiteCommandService;
import com.horizon.ecotrack.platform.organization.application.queryservices.SiteQueryService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSitesByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSiteByIdQuery;
import com.horizon.ecotrack.platform.organization.interfaces.rest.resources.SaveSiteResource;
import com.horizon.ecotrack.platform.organization.interfaces.rest.resources.SiteResource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * REST controller for organization sites.
 *
 * @author Javier Tello Murga
 */
@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/sites")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(
        name = "Organization Management",
        description = "Organization and site management"
)
public class SitesController {

    private final SiteCommandService commandService;

    private final SiteQueryService queryService;

    public SitesController(
            SiteCommandService commandService,
            SiteQueryService queryService
    ) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List organization sites")
    public List<SiteResource> getSites(
            @PathVariable Long organizationId
    ) {
        return queryService
                .handle(
                        new GetSitesByOrganizationIdQuery(
                                organizationId
                        )
                )
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{siteId}")
    @Operation(summary = "Get site by ID")
    public ResponseEntity<SiteResource> getSiteById(
            @PathVariable Long organizationId,
            @PathVariable Long siteId
    ) {
        return queryService
                .handle(
                        new GetSiteByIdQuery(
                                organizationId,
                                siteId
                        )
                )
                .map(this::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @PostMapping
    @Operation(summary = "Create organization site")
    public ResponseEntity<SiteResource> createSite(
            @PathVariable Long organizationId,
            @Valid @RequestBody SaveSiteResource request
    ) {
        var command = new CreateSiteCommand(
                organizationId,
                request.name(),
                request.location(),
                request.active()
        );

        var site = commandService.handle(command);

        var location = URI.create(
                "/api/v1/organizations/"
                        + organizationId
                        + "/sites/"
                        + site.getId()
        );

        return ResponseEntity
                .created(location)
                .body(toResource(site));
    }

    @PutMapping("/{siteId}")
    @Operation(summary = "Update organization site")
    public SiteResource updateSite(
            @PathVariable Long organizationId,
            @PathVariable Long siteId,
            @Valid @RequestBody SaveSiteResource request
    ) {
        var command = new UpdateSiteCommand(
                organizationId,
                siteId,
                request.name(),
                request.location(),
                request.active()
        );

        return toResource(
                commandService.handle(command)
        );
    }

    @DeleteMapping("/{siteId}")
    @Operation(
            summary = "Delete organization site",
            description = "Temporarily restricted until dependency validation is implemented"
    )
    public ResponseEntity<Void> deleteSite(
            @PathVariable Long organizationId,
            @PathVariable Long siteId
    ) {
        commandService.handle(
                new DeleteSiteCommand(
                        organizationId,
                        siteId
                )
        );

        return ResponseEntity.noContent().build();
    }

    private SiteResource toResource(Site site) {

        return new SiteResource(
                site.getId(),
                site.getOrganizationId(),
                site.getName(),
                site.getLocation(),
                site.isActive(),
                site.getAssignedUsers()
        );
    }
}
