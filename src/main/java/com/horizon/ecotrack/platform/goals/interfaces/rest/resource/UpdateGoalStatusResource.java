package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Schema(description = "New status of a reduction goal (US-24)")
public record UpdateGoalStatusResource(
        @Schema(example = "AT_RISK", allowableValues = {"ACTIVE", "AT_RISK", "ACHIEVED"})
        @NotBlank @Pattern(regexp = "ACTIVE|AT_RISK|ACHIEVED") String status) {}
