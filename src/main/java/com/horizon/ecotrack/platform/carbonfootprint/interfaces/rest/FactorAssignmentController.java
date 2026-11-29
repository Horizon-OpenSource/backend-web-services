package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest;

import com.horizon.ecotrack.platform.carbonfootprint.application.FactorAssignmentService;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.FactorAssignmentRequest;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.FactorAssignmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@org.springframework.security.access.prepost.PreAuthorize("denyAll()")
@RestController
@RequestMapping("/api/v1/factor-assignments")
@Tag(name = "Factor assignments", description = "Emission factor selected for each activity data record (US-46)")
public class FactorAssignmentController {
    private final FactorAssignmentService service;
    public FactorAssignmentController(FactorAssignmentService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "List the factor selections of an organization")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<FactorAssignmentResponse> list(@RequestParam("organizationId") Long organizationId) {
        return service.list(organizationId).stream().map(FactorAssignmentResponse::from).toList();
    }

    @PutMapping("/{activityDataId}")
    @Operation(summary = "Select or replace the emission factor of an activity data record",
            description = "The factor must have the same scope and unit as the activity data.")
    @ApiResponse(responseCode = "200", description = "Factor selected")
    @ApiResponse(responseCode = "400", description = "The factor is not compatible with the activity data")
    @ApiResponse(responseCode = "404", description = "Activity data or emission factor not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#request.organizationId()) and @tenantAccess.activity(#activityDataId)")
    public FactorAssignmentResponse assign(@PathVariable("activityDataId") String activityDataId,
                                           @Valid @RequestBody FactorAssignmentRequest request) {
        return FactorAssignmentResponse.from(service.assign(request.organizationId(), activityDataId, request.emissionFactorId()));
    }

    @DeleteMapping("/{activityDataId}")
    @Operation(summary = "Remove the emission factor selected for an activity data record")
    @ApiResponse(responseCode = "204", description = "Selection removed")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#organizationId) and @tenantAccess.activity(#activityDataId)")
    public ResponseEntity<Void> unassign(@PathVariable("activityDataId") String activityDataId,
                                         @RequestParam("organizationId") Long organizationId) {
        service.unassign(organizationId, activityDataId);
        return ResponseEntity.noContent().build();
    }
}
