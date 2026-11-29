package com.horizon.ecotrack.platform.iam.application.internal.services;

import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;

import com.horizon.ecotrack.platform.organization.application.commandservices.OrganizationCommandService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Organization;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateOrganizationCommand;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Registers an organization and assigns its creator
 * the administrator role.
 */
@Service
public class OrganizationOnboardingService {

    private final UserAccountRepository accounts;
    private final OrganizationCommandService organizations;

    public OrganizationOnboardingService(
            UserAccountRepository accounts,
            OrganizationCommandService organizations
    ) {
        this.accounts = accounts;
        this.organizations = organizations;
    }

    @Transactional
    public Organization registerOrganization(
            Long userId,
            CreateOrganizationCommand command
    ) {

        var account = accounts.findLockedById(userId)
                .filter(user -> user.isActive())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account is unavailable"
                        )
                );

        if (account.getOrganizationId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User already belongs to an organization"
            );
        }

        var organization = organizations.handle(command);

        account.assignOrganization(
                organization.getId(),
                Role.ADMIN
        );

        accounts.save(account);

        return organization;
    }
}