package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "Environmental initiative of a reduction plan (US-39)")
public record RegisterInitiativeResource(
        @Schema(example = "LED lighting in Lima plant") @NotBlank @Size(max = 120) String name,
        @Size(max = 500) String description,
        @Schema(description = "Optional expected reduction in kgCO2e", example = "800") @Positive BigDecimal expectedReduction) {}
