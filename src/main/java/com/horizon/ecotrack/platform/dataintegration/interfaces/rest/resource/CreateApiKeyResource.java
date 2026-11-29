package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateApiKeyResource(@NotNull @Positive Long organizationId, @NotBlank @Size(max = 80) String name) {}
