package com.horizon.ecotrack.platform.iam.infrastructure.security;

import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrganizationAccessPolicyTest {

    private static final String ROOT =
            "/api/v1/organizations";

    private final AccountView admin = new AccountView(
            1L,
            "Test Admin",
            "admin@example.com",
            10L,
            Role.ADMIN
    );

    private final AccountView analyst = new AccountView(
            2L,
            "Test Analyst",
            "analyst@example.com",
            10L,
            Role.ENVIRONMENTAL_ANALYST
    );

    private final AccountView newUser = new AccountView(
            3L,
            "Test User",
            "user@example.com",
            null,
            null
    );

    @Test
    void anonymousUserCannotAccessOrganizations() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        null, "GET", ROOT
                )
        ).isFalse();
    }

    @Test
    void newUserCanRegisterAnOrganization() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        newUser, "POST", ROOT
                )
        ).isTrue();
    }

    @Test
    void existingMemberCannotRegisterAnotherOrganization() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        admin, "POST", ROOT
                )
        ).isFalse();
    }

    @Test
    void adminCanManageOwnedOrganization() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        admin,
                        "PATCH",
                        ROOT + "/10"
                )
        ).isTrue();

        assertThat(
                OrganizationAccessPolicy.allows(
                        admin,
                        "POST",
                        ROOT + "/10/sites"
                )
        ).isTrue();
    }

    @Test
    void analystCanReadButCannotModifyOrganization() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        analyst,
                        "GET",
                        ROOT + "/10/sites"
                )
        ).isTrue();

        assertThat(
                OrganizationAccessPolicy.allows(
                        analyst,
                        "POST",
                        ROOT + "/10/sites"
                )
        ).isFalse();
    }

    @Test
    void adminCannotAccessAnotherOrganization() {

        assertThat(
                OrganizationAccessPolicy.allows(
                        admin,
                        "GET",
                        ROOT + "/20"
                )
        ).isFalse();

        assertThat(
                OrganizationAccessPolicy.allows(
                        admin,
                        "DELETE",
                        ROOT + "/20/sites/1"
                )
        ).isFalse();
    }
}