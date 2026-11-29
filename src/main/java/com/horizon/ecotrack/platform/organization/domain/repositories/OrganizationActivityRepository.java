package com.horizon.ecotrack.platform.organization.domain.repositories;

import com.horizon.ecotrack.platform.organization.domain.model.entities.OrganizationActivity;

import java.util.List;

public interface OrganizationActivityRepository {

    OrganizationActivity save(
            OrganizationActivity activity
    );

    List<OrganizationActivity> findAllByOrganizationId(
            Long organizationId
    );
}
