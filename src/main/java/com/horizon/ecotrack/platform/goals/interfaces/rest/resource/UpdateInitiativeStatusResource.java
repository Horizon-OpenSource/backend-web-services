package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "New status of an environmental initiative")
public record UpdateInitiativeStatusResource(
        @Schema(example = "IN_PROGRESS", allowableValues = {"PLANNED", "IN_PROGRESS", "COMPLETED"})
        @NotBlank @Pattern(regexp = "PLANNED|IN_PROGRESS|COMPLETED") String status) {}
