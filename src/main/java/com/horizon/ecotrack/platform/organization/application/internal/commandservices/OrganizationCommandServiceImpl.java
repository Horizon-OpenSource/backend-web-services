package com.horizon.ecotrack.platform.organization.application.internal.commandservices;

import com.horizon.ecotrack.platform.organization.application.commandservices.OrganizationCommandService;
import com.horizon.ecotrack.platform.organization.application.internal.services.OrganizationActivityService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Organization;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateOrganizationCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateOrganizationCommand;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
public class OrganizationCommandServiceImpl
        implements OrganizationCommandService {

    private final OrganizationRepository repository;
    private final OrganizationActivityService activityService;

    public OrganizationCommandServiceImpl(
            OrganizationRepository repository,
            OrganizationActivityService activityService
    ) {
        this.repository = repository;
        this.activityService = activityService;
    }

    @Override
    @Transactional
    public Organization handle(
            CreateOrganizationCommand command
    ) {

        var organization = new Organization(
                command.name(),
                command.industry(),
                command.addressLine1(),
                command.addressLine2(),
                command.city(),
                command.stateProvince(),
                command.postalCode(),
                command.country(),
                command.contactEmail(),
                command.phone(),
                command.activeUsers()
        ).changePlan(command.plan());

        var saved = repository.save(organization);

        activityService.register(
                saved.getId(),
                "ORGANIZATION_CREATED",
                "Registered organization: " + saved.getName()
        );

        return saved;
    }

    @Override
    @Transactional
    public Organization changePlan(Long organizationId, String plan) {
        var organization = repository.findById(organizationId)
                .orElseThrow(() -> new NoSuchElementException("Organization not found: " + organizationId));
        String previous = organization.getPlan();
        organization.changePlan(plan);
        if (previous.equals(plan)) return organization;
        var saved = repository.save(organization);
        activityService.register(organizationId, "PLAN_CHANGED", "Plan changed: " + previous + " -> " + plan);
        return saved;
    }

    @Override
    @Transactional
    public Organization handle(
            UpdateOrganizationCommand command
    ) {

        var organization = repository
                .findById(command.organizationId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Organization not found: "
                                + command.organizationId()
                ));

        organization.updateInformation(
                command.name(),
                command.industry(),
                command.addressLine1(),
                command.addressLine2(),
                command.city(),
                command.stateProvince(),
                command.postalCode(),
                command.country(),
                command.contactEmail(),
                command.phone()
        );

        organization.updateActiveUsers(
                command.activeUsers()
        );

        var saved = repository.save(organization);

        activityService.register(
                saved.getId(),
                "ORGANIZATION_UPDATED",
                "Updated organization information"
        );

        return saved;
    }
}
