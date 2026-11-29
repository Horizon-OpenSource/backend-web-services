package com.horizon.ecotrack.platform.emissions.interfaces.rest;

import com.horizon.ecotrack.platform.emissions.application.ActivityDataService;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityOrigin;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.resource.ActivityDataRequest;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.resource.ActivityDataResponse;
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
@RequestMapping("/api/v1/activity-data")
@Tag(name = "Activity data", description = "Emissions Management: measured activity of each emission source and period")
public class ActivityDataController {
    private final ActivityDataService service;
    public ActivityDataController(ActivityDataService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "List activity data", description = "Every filter is optional and they are combined.")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<ActivityDataResponse> list(
            @Parameter(description = "Organization that owns the emission source") @RequestParam(value = "organizationId", required = false) Long organizationId,
            @Parameter(description = "Emission source") @RequestParam(value = "emissionSourceId", required = false) String sourceId,
            @Parameter(description = "Reporting period in YYYY-MM format") @RequestParam(value = "period", required = false) String period,
            @Parameter(description = "SCOPE_1, SCOPE_2 or SCOPE_3") @RequestParam(value = "scope", required = false) EmissionScope scope) {
        return service.list(organizationId, sourceId, period, scope).stream().map(ActivityDataResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get activity data")
    @ApiResponse(responseCode = "404", description = "Activity data not found")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.activity(#id)")
    public ActivityDataResponse get(@PathVariable("id") String id) {
        return ActivityDataResponse.from(service.get(id));
    }

    @PostMapping
    @Operation(summary = "Record activity data for an existing emission source")
    @ApiResponse(responseCode = "201", description = "Activity data recorded")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "404", description = "Emission source not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.source(#request.emissionSourceId())")
    public ResponseEntity<ActivityDataResponse> create(@Valid @RequestBody ActivityDataRequest request) {
        var activity = service.create(request.emissionSourceId(), request.period(), request.quantity(), request.unit(), ActivityOrigin.valueOf(request.origin()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(activity.getId()).toUri();
        return ResponseEntity.created(location).body(ActivityDataResponse.from(activity));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace the editable data of activity data")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.activity(#id) and @tenantAccess.source(#request.emissionSourceId())")
    public ActivityDataResponse update(@PathVariable("id") String id, @Valid @RequestBody ActivityDataRequest request) {
        return ActivityDataResponse.from(service.update(id, request.emissionSourceId(), request.period(), request.quantity(), request.unit(), ActivityOrigin.valueOf(request.origin())));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete activity data")
    @ApiResponse(responseCode = "204", description = "Activity data deleted")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.activity(#id)")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
