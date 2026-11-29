package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Emission factor selected for an activity data record")
public record FactorAssignmentRequest(
        @Schema(example = "1") @NotNull @Positive Long organizationId,
        @NotBlank @Size(max = 36) String emissionFactorId) {}
