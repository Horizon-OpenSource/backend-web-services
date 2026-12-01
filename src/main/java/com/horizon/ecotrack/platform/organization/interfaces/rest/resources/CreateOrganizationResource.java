package com.horizon.ecotrack.platform.organization.interfaces.rest.resources;

import jakarta.validation.constraints.*;

public record CreateOrganizationResource(
        @NotBlank String name,
        @NotBlank String industry,
        @NotBlank String addressLine1,
        String addressLine2,
        @NotBlank String city,
        @NotBlank String stateProvince,
        String postalCode,
        @NotBlank String country,
        @NotBlank @Email String contactEmail,
        @NotBlank String phone,
        @NotNull @Min(0) Integer activeUsers,
        @Pattern(regexp = "basic|pro|enterprise") String plan
) {
    public CreateOrganizationResource(String name, String industry, String addressLine1,
            String addressLine2, String city, String stateProvince, String postalCode,
            String country, String contactEmail, String phone, Integer activeUsers) {
        this(name, industry, addressLine1, addressLine2, city, stateProvince, postalCode,
                country, contactEmail, phone, activeUsers, "basic");
    }
}
