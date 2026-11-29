package com.horizon.ecotrack.platform.organization.interfaces.rest;

import com.horizon.ecotrack.platform.organization.application.internal.services.OrganizationActivityService;
import com.horizon.ecotrack.platform.organization.domain.model.entities.OrganizationActivity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/organizations/{organizationId}/activities")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Organization Management")
public class OrganizationActivitiesController {

    private final OrganizationActivityService activityService;

    public OrganizationActivitiesController(
            OrganizationActivityService activityService
    ) {
        this.activityService = activityService;
    }

    @GetMapping
    @Operation(summary = "Get organization activity history")
    public List<OrganizationActivity> getActivities(
            @PathVariable Long organizationId
    ) {
        return activityService.getActivities(
                organizationId
        );
    }
}
