package com.horizon.ecotrack.platform.organization.interfaces.rest;

import com.horizon.ecotrack.platform.organization.application.commandservices.BusinessUnitCommandService;
import com.horizon.ecotrack.platform.organization.application.queryservices.BusinessUnitQueryService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitsByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitByIdQuery;
import com.horizon.ecotrack.platform.organization.interfaces.rest.resources.SaveBusinessUnitResource;
import com.horizon.ecotrack.platform.organization.interfaces.rest.resources.BusinessUnitResource;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/business-units")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Organization Management")
public class BusinessUnitsController {

    private final BusinessUnitCommandService commandService;
    private final BusinessUnitQueryService queryService;

    public BusinessUnitsController(
            BusinessUnitCommandService commandService,
            BusinessUnitQueryService queryService
    ) {
        this.commandService = commandService;
        this.queryService = queryService;
    }

    @GetMapping
    @Operation(summary = "List organization business units")
    public List<BusinessUnitResource> getBusinessUnits(
            @PathVariable Long organizationId
    ) {
        return queryService.handle(
                        new GetBusinessUnitsByOrganizationIdQuery(
                                organizationId
                        )
                )
                .stream()
                .map(this::toResource)
                .toList();
    }

    @GetMapping("/{unitId}")
    @Operation(summary = "Get business unit by ID")
    public ResponseEntity<BusinessUnitResource> getBusinessUnit(
            @PathVariable Long organizationId,
            @PathVariable Long unitId
    ) {
        return queryService.handle(
                        new GetBusinessUnitByIdQuery(
                                organizationId,
                                unitId
                        )
                )
                .map(this::toResource)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create business unit")
    public ResponseEntity<BusinessUnitResource> create(
            @PathVariable Long organizationId,
            @Valid @RequestBody SaveBusinessUnitResource request
    ) {
        var command = new CreateBusinessUnitCommand(
                organizationId,
                request.siteId(),
                request.name(),
                request.code(),
                request.responsible(),
                request.description(),
                request.active()
        );

        var unit = commandService.handle(command);

        var location = URI.create(
                "/api/v1/organizations/"
                        + organizationId
                        + "/business-units/"
                        + unit.getId()
        );

        return ResponseEntity.created(location)
                .body(toResource(unit));
    }

    @PutMapping("/{unitId}")
    @Operation(summary = "Update business unit")
    public BusinessUnitResource update(
            @PathVariable Long organizationId,
            @PathVariable Long unitId,
            @Valid @RequestBody SaveBusinessUnitResource request
    ) {
        var command = new UpdateBusinessUnitCommand(
                organizationId,
                unitId,
                request.siteId(),
                request.name(),
                request.code(),
                request.responsible(),
                request.description(),
                request.active()
        );

        return toResource(commandService.handle(command));
    }

    @DeleteMapping("/{unitId}")
    @Operation(summary = "Delete business unit")
    public ResponseEntity<Void> delete(
            @PathVariable Long organizationId,
            @PathVariable Long unitId
    ) {
        commandService.handle(
                new DeleteBusinessUnitCommand(
                        organizationId,
                        unitId
                )
        );

        return ResponseEntity.noContent().build();
    }

    private BusinessUnitResource toResource(BusinessUnit unit) {

        return new BusinessUnitResource(
                unit.getId(),
                unit.getOrganizationId(),
                unit.getSiteId(),
                unit.getName(),
                unit.getCode(),
                unit.getResponsible(),
                unit.getDescription(),
                unit.isActive(),
                unit.getEmissionSourceCount()
        );
    }
}
