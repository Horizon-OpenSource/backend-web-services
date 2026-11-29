package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest;

import com.horizon.ecotrack.platform.carbonfootprint.application.CalculateFootprintCommand;
import com.horizon.ecotrack.platform.carbonfootprint.application.FootprintCalculationService;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.CalculateFootprintRequest;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.FootprintCalculationResponse;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.FootprintResultsResponse;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource.HistoryEntryResponse;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/v1/footprint-calculations")
@Tag(name = "Footprint calculations", description = "Carbon footprint calculation, results by scope and history")
public class FootprintCalculationController {
    private final FootprintCalculationService service;
    public FootprintCalculationController(FootprintCalculationService service) { this.service = service; }

    @PostMapping
    @Operation(summary = "Calculate the footprint of a period (US-34)",
            description = "Reads the activity data of the period from Emissions Management and applies the selected "
                    + "emission factors. Previous calculations of the period are kept in the history.")
    @ApiResponse(responseCode = "201", description = "Footprint calculated")
    @ApiResponse(responseCode = "422", description = "The calculation cannot be completed; the pending items are listed")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#request.organizationId())")
    public ResponseEntity<FootprintCalculationResponse> calculate(@Valid @RequestBody CalculateFootprintRequest request) {
        var calculation = service.calculate(new CalculateFootprintCommand(request.organizationId(), request.period()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(calculation.getId()).toUri();
        return ResponseEntity.created(location).body(FootprintCalculationResponse.from(calculation));
    }

    @GetMapping
    @Operation(summary = "List the calculations of an organization, newest first, optionally for one period")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<FootprintCalculationResponse> list(@RequestParam("organizationId") Long organizationId,
                                                   @RequestParam(value = "period", required = false) String period) {
        return service.list(organizationId, period).stream().map(FootprintCalculationResponse::from).toList();
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the latest calculation of each calculated period, with its items")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<FootprintCalculationResponse> latest(@RequestParam("organizationId") Long organizationId) {
        return service.latestByPeriod(organizationId).stream().map(FootprintCalculationResponse::from).toList();
    }

    @GetMapping("/results")
    @Operation(summary = "Get the total and the results by scope of a period (US-35, US-36)")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public FootprintResultsResponse results(@RequestParam("organizationId") Long organizationId,
                                            @RequestParam("period") String period) {
        return FootprintResultsResponse.from(service.resultsOf(organizationId, period));
    }

    @GetMapping("/history")
    @Operation(summary = "Get the history of calculations of an organization, including recalculations (US-37)")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<HistoryEntryResponse> history(@RequestParam("organizationId") Long organizationId) {
        return service.history(organizationId).stream().map(HistoryEntryResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a calculation with its items")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.calculation(#id)")
    public FootprintCalculationResponse get(@PathVariable("id") String id) {
        return FootprintCalculationResponse.from(service.get(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a calculation")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.calculation(#id)")
    public ResponseEntity<Void> delete(@PathVariable("id") String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
