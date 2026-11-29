package com.horizon.ecotrack.platform.organization.application.internal.queryservices;

import com.horizon.ecotrack.platform.organization.application.queryservices.BusinessUnitQueryService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitsByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetBusinessUnitByIdQuery;
import com.horizon.ecotrack.platform.organization.domain.repositories.BusinessUnitRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class BusinessUnitQueryServiceImpl
        implements BusinessUnitQueryService {

    private final BusinessUnitRepository businessUnitRepository;
    private final OrganizationRepository organizationRepository;

    public BusinessUnitQueryServiceImpl(
            BusinessUnitRepository businessUnitRepository,
            OrganizationRepository organizationRepository
    ) {
        this.businessUnitRepository = businessUnitRepository;
        this.organizationRepository = organizationRepository;
    }

    @Override
    public List<BusinessUnit> handle(
            GetBusinessUnitsByOrganizationIdQuery query
    ) {
        validateOrganization(query.organizationId());

        return businessUnitRepository
                .findAllByOrganizationId(
                        query.organizationId()
                );
    }

    @Override
    public Optional<BusinessUnit> handle(
            GetBusinessUnitByIdQuery query
    ) {
        validateOrganization(query.organizationId());

        if (query.businessUnitId() == null
                || query.businessUnitId() <= 0) {
            throw new IllegalArgumentException(
                    "A valid business unit ID is required"
            );
        }

        return businessUnitRepository
                .findById(query.businessUnitId())
                .filter(unit ->
                        query.organizationId().equals(
                                unit.getOrganizationId()
                        )
                );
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
