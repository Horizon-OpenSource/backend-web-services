package com.horizon.ecotrack.platform.organization.application.internal.services;

import com.horizon.ecotrack.platform.organization.domain.model.entities.OrganizationActivity;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationActivityRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrganizationActivityService {

    private final OrganizationActivityRepository activityRepository;
    private final OrganizationRepository organizationRepository;

    public OrganizationActivityService(
            OrganizationActivityRepository activityRepository,
            OrganizationRepository organizationRepository
    ) {
        this.activityRepository = activityRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public OrganizationActivity register(
            Long organizationId,
            String type,
            String description
    ) {

        validateOrganization(organizationId);

        var activity = new OrganizationActivity(
                null,
                organizationId,
                type,
                description,
                Instant.now()
        );

        return activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public List<OrganizationActivity> getActivities(
            Long organizationId
    ) {

        validateOrganization(organizationId);

        return activityRepository
                .findAllByOrganizationId(organizationId);
    }

    private void validateOrganization(Long organizationId) {

        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }

        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Organization not found: " + organizationId
                ));
    }
}
