package com.horizon.ecotrack.platform.organization.interfaces.rest.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request resource for creating and updating sites.
 *
 * @author Javier Tello Murga
 */
public record SaveSiteResource(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 255)
        String location,

        @NotNull
        Boolean active

) {
}
