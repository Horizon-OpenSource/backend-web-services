package com.horizon.ecotrack.platform.goals.interfaces.rest;

import com.horizon.ecotrack.platform.goals.application.ReductionGoalService;
import com.horizon.ecotrack.platform.goals.domain.model.GoalIndicator;
import com.horizon.ecotrack.platform.goals.domain.model.GoalStatus;
import com.horizon.ecotrack.platform.goals.domain.model.InitiativeStatus;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.CreateReductionPlanResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.EditReductionGoalResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.ReductionGoalResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.RegisterInitiativeResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.RegisterReductionGoalResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.UpdateGoalStatusResource;
import com.horizon.ecotrack.platform.goals.interfaces.rest.resource.UpdateInitiativeStatusResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Goals and Reduction Plans. Every response returns the whole goal with its plans, initiatives
 * and progress, because plans and initiatives belong to the ReductionGoal aggregate.
 */
@org.springframework.security.access.prepost.PreAuthorize("denyAll()")
@RestController
@RequestMapping("/api/v1/reduction-goals")
@Tag(name = "Reduction goals", description = "Goals and Reduction Plans: goals, reduction plans, environmental initiatives and progress")
public class ReductionGoalController {
    private final ReductionGoalService service;
    public ReductionGoalController(ReductionGoalService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "List the goals of an organization with their progress (US-22, US-40)")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<ReductionGoalResource> list(@RequestParam("organizationId") Long organizationId) {
        return service.list(organizationId).stream().map(ReductionGoalResource::from).toList();
    }

    @GetMapping("/{goalId}")
    @Operation(summary = "Get a goal with its plans, initiatives and progress")
    @ApiResponse(responseCode = "404", description = "Reduction goal not found")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.goal(#goalId)")
    public ReductionGoalResource get(@PathVariable("goalId") String goalId) {
        return ReductionGoalResource.from(service.get(goalId));
    }

    @PostMapping
    @Operation(summary = "Register a reduction goal (US-21)",
            description = "The target must be lower than the baseline and the target date must be in the future.")
    @ApiResponse(responseCode = "201", description = "Goal registered")
    @ApiResponse(responseCode = "400", description = "Invalid data")
    @ApiResponse(responseCode = "404", description = "Organization not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.owns(#request.organizationId())")
    public ResponseEntity<ReductionGoalResource> register(@Valid @RequestBody RegisterReductionGoalResource request) {
        var created = service.register(request.organizationId(), request.name(), GoalIndicator.valueOf(request.indicator()),
                request.baselineValue(), request.targetValue(), request.targetDate());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(created.goal().getId()).toUri();
        return ResponseEntity.created(location).body(ReductionGoalResource.from(created));
    }

    @PutMapping("/{goalId}")
    @Operation(summary = "Edit a reduction goal (US-23)")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ReductionGoalResource edit(@PathVariable("goalId") String goalId, @Valid @RequestBody EditReductionGoalResource request) {
        return ReductionGoalResource.from(service.edit(goalId, request.name(), GoalIndicator.valueOf(request.indicator()),
                request.baselineValue(), request.targetValue(), request.targetDate()));
    }

    @PatchMapping("/{goalId}/status")
    @Operation(summary = "Update the status of a reduction goal (US-24)")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ReductionGoalResource updateStatus(@PathVariable("goalId") String goalId,
                                              @Valid @RequestBody UpdateGoalStatusResource request) {
        return ReductionGoalResource.from(service.updateStatus(goalId, GoalStatus.valueOf(request.status())));
    }

    @DeleteMapping("/{goalId}")
    @Operation(summary = "Delete a reduction goal with its plans and initiatives (US-25)")
    @ApiResponse(responseCode = "204", description = "Goal deleted")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ResponseEntity<Void> delete(@PathVariable("goalId") String goalId) {
        service.delete(goalId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{goalId}/plans")
    @Operation(summary = "Create a reduction plan for a goal (US-38)")
    @ApiResponse(responseCode = "201", description = "Plan created; the updated goal is returned")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ResponseEntity<ReductionGoalResource> createPlan(@PathVariable("goalId") String goalId,
                                                            @Valid @RequestBody CreateReductionPlanResource request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ReductionGoalResource.from(
                service.createReductionPlan(goalId, request.name(), request.description(), request.responsible())));
    }

    @DeleteMapping("/{goalId}/plans/{planId}")
    @Operation(summary = "Delete a reduction plan with its initiatives")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ReductionGoalResource deletePlan(@PathVariable("goalId") String goalId, @PathVariable("planId") String planId) {
        return ReductionGoalResource.from(service.removeReductionPlan(goalId, planId));
    }

    @PostMapping("/{goalId}/plans/{planId}/initiatives")
    @Operation(summary = "Register an environmental initiative in a plan (US-39)")
    @ApiResponse(responseCode = "201", description = "Initiative registered; the updated goal is returned")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ResponseEntity<ReductionGoalResource> registerInitiative(@PathVariable("goalId") String goalId,
                                                                    @PathVariable("planId") String planId,
                                                                    @Valid @RequestBody RegisterInitiativeResource request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ReductionGoalResource.from(service.registerInitiative(
                goalId, planId, request.name(), request.description(), request.expectedReduction())));
    }

    @PatchMapping("/{goalId}/plans/{planId}/initiatives/{initiativeId}/status")
    @Operation(summary = "Update the status of an environmental initiative")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ReductionGoalResource updateInitiativeStatus(@PathVariable("goalId") String goalId,
                                                        @PathVariable("planId") String planId,
                                                        @PathVariable("initiativeId") String initiativeId,
                                                        @Valid @RequestBody UpdateInitiativeStatusResource request) {
        return ReductionGoalResource.from(service.updateInitiativeStatus(goalId, planId, initiativeId,
                InitiativeStatus.valueOf(request.status())));
    }

    @DeleteMapping("/{goalId}/plans/{planId}/initiatives/{initiativeId}")
    @Operation(summary = "Delete an environmental initiative")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','SUSTAINABILITY_LEAD') and @tenantAccess.goal(#goalId)")
    public ReductionGoalResource deleteInitiative(@PathVariable("goalId") String goalId, @PathVariable("planId") String planId,
                                                  @PathVariable("initiativeId") String initiativeId) {
        return ReductionGoalResource.from(service.removeInitiative(goalId, planId, initiativeId));
    }
}
