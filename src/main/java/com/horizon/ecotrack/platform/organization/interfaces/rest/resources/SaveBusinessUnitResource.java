package com.horizon.ecotrack.platform.organization.interfaces.rest.resources;

import jakarta.validation.constraints.*;

public record SaveBusinessUnitResource(

        @NotNull
        @Positive
        Long siteId,

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 50)
        String code,

        @NotBlank
        @Size(max = 150)
        String responsible,

        @Size(max = 500)
        String description,

        @NotNull
        Boolean active

) {
}
