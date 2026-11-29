package com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Schema(description = "Period to calculate. Activity data is read from Emissions Management.")
public record CalculateFootprintRequest(
        @Schema(example = "1") @NotNull @Positive Long organizationId,
        @Schema(example = "2026-10") @NotBlank @Pattern(regexp = "^(?!0000)\\d{4}-(0[1-9]|1[0-2])$") String period) {}
