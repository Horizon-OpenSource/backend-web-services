package com.horizon.ecotrack.platform.iam.application;

import com.horizon.ecotrack.platform.iam.application.internal.services.OrganizationOnboardingService;
import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;

import com.horizon.ecotrack.platform.organization.application.commandservices.OrganizationCommandService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Organization;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateOrganizationCommand;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrganizationOnboardingServiceTest {

    private final UserAccountRepository accounts =
            mock(UserAccountRepository.class);

    private final OrganizationCommandService organizations =
            mock(OrganizationCommandService.class);

    private final OrganizationOnboardingService service =
            new OrganizationOnboardingService(
                    accounts,
                    organizations
            );

    @Test
    void organizationCreatorBecomesAdministrator() {

        var account = new UserAccount(
                "Test User",
                "test@example.com",
                "test-hash"
        );

        var command =
                mock(CreateOrganizationCommand.class);

        var organization =
                mock(Organization.class);

        when(accounts.findLockedById(1L))
                .thenReturn(Optional.of(account));

        when(organizations.handle(command))
                .thenReturn(organization);

        when(organization.getId())
                .thenReturn(10L);

        service.registerOrganization(1L, command);

        assertThat(account.getOrganizationId())
                .isEqualTo(10L);

        assertThat(account.getRole())
                .isEqualTo(Role.ADMIN);

        verify(accounts).save(account);
    }

    @Test
    void existingMemberCannotCreateAnotherOrganization() {

        var account = new UserAccount(
                "Test User",
                "test@example.com",
                "test-hash"
        );

        account.assignOrganization(
                10L,
                Role.ADMIN
        );

        when(accounts.findLockedById(1L))
                .thenReturn(Optional.of(account));

        var command =
                mock(CreateOrganizationCommand.class);

        assertThatThrownBy(() ->
                service.registerOrganization(
                        1L,
                        command
                )
        ).isInstanceOf(ResponseStatusException.class);

        verifyNoInteractions(organizations);
    }
}