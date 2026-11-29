package com.horizon.ecotrack.platform.emissions.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Data required to register or replace an emission source")
public record EmissionSourceRequest(
        @Schema(example = "1") @NotNull @Positive Long organizationId,
        @Schema(example = "3") @NotBlank @Size(max = 128) String facilityId,
        @Schema(example = "Lima Production Plant") @NotBlank @Size(max = 120) String facilityName,
        @Schema(example = "Natural gas boiler") @NotBlank @Size(max = 120) String name,
        @Schema(example = "Stationary combustion") @NotBlank @Size(max = 100) String type,
        @Schema(example = "SCOPE_1", allowableValues = {"SCOPE_1", "SCOPE_2", "SCOPE_3"})
        @NotBlank @Pattern(regexp = "SCOPE_[123]") String scope) {}
