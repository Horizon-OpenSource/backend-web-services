package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Reduction plan of a goal (US-38)")
public record CreateReductionPlanResource(
        @Schema(example = "Energy efficiency plan") @NotBlank @Size(max = 120) String name,
        @Schema(example = "Replace lighting and optimize HVAC schedules") @Size(max = 500) String description,
        @Schema(example = "Operations Supervisor") @Size(max = 120) String responsible) {}
