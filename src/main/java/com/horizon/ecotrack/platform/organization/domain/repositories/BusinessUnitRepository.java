package com.horizon.ecotrack.platform.organization.domain.repositories;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;

import java.util.List;
import java.util.Optional;

public interface BusinessUnitRepository {

    BusinessUnit save(BusinessUnit businessUnit);

    Optional<BusinessUnit> findById(Long id);

    List<BusinessUnit> findAllByOrganizationId(Long organizationId);

    boolean existsBySiteId(Long siteId);

    void deleteById(Long id);
}
