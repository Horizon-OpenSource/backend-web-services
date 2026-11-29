package com.horizon.ecotrack.platform.emissions.interfaces.rest;

import com.horizon.ecotrack.platform.emissions.application.EmissionSourceService;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.resource.EmissionSourceRequest;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.resource.EmissionSourceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@org.springframework.security.access.prepost.PreAuthorize("denyAll()")
@RestController
@RequestMapping("/api/v1/emission-sources")
@Tag(name = "Emission sources", description = "Emissions Management: sources of greenhouse gas emissions at each facility")
public class EmissionSourceController {
    private final EmissionSourceService service;
    public EmissionSourceController(EmissionSourceService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "List emission sources", description = "Every filter is optional and they are combined.")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<EmissionSourceResponse> list(
            @Parameter(description = "Organization that owns the sources") @RequestParam(value = "organizationId", required = false) Long organizationId,
            @Parameter(description = "SCOPE_1, SCOPE_2 or SCOPE_3") @RequestParam(value = "scope", required = false) EmissionScope scope,
            @Parameter(description = "Facility of the organization") @RequestParam(value = "facilityId", required = false) String facilityId) {
        return service.list(organizationId, scope, facilityId).stream().map(EmissionSourceResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an emission source")
    @ApiResponse(responseCode = "404", description = "Emission source not found")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.source(#id)")
    public EmissionSourceResponse get(@PathVariable("id") String id) {
        return EmissionSourceResponse.from(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Register an emission source", description = "The organization must exist in Organization Management.")
    @ApiResponse(responseCode = "201", description = "Emission source registered")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "404", description = "Organization not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#request.organizationId()) and @tenantAccess.facility(#request.facilityId())")
    public ResponseEntity<EmissionSourceResponse> create(@Valid @RequestBody EmissionSourceRequest request) {
        var source = service.create(request.organizationId(), request.facilityId(), request.facilityName(), request.name(),
                request.type(), EmissionScope.valueOf(request.scope()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(source.getId()).toUri();
        return ResponseEntity.created(location).body(EmissionSourceResponse.from(source));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace the editable data of an emission source", description = "The organization cannot be changed.")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.source(#id) and @tenantAccess.owns(#request.organizationId()) and @tenantAccess.facility(#request.facilityId())")
    public EmissionSourceResponse update(@PathVariable("id") String id, @Valid @RequestBody EmissionSourceRequest request) {
        return EmissionSourceResponse.from(service.update(id, request.organizationId(), request.facilityId(),
                request.facilityName(), request.name(), request.type(), EmissionScope.valueOf(request.scope())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an emission source")
    @ApiResponse(responseCode = "204", description = "Emission source deleted")
    @ApiResponse(responseCode = "409", description = "The source still has activity data")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.source(#id)")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
