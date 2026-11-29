package com.horizon.ecotrack.platform.iam.application.internal.services;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;

public record AccountView(
        Long id,
        String fullName,
        String email,
        Long organizationId,
        Role role
) {

    public static AccountView from(UserAccount account) {

        return new AccountView(
                account.getId(),
                account.getFullName(),
                account.getEmail(),
                account.getOrganizationId(),
                account.getRole()
        );
    }
}