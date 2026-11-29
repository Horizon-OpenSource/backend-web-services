package com.horizon.ecotrack.platform.organization.application.internal.commandservices;

import com.horizon.ecotrack.platform.organization.application.commandservices.BusinessUnitCommandService;
import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.repositories.BusinessUnitRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.OrganizationRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.SiteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

import com.horizon.ecotrack.platform.organization.application.internal.services.OrganizationActivityService;

@Service
public class BusinessUnitCommandServiceImpl
        implements BusinessUnitCommandService {

    private final BusinessUnitRepository businessUnitRepository;
    private final OrganizationRepository organizationRepository;
    private final SiteRepository siteRepository;
    private final OrganizationActivityService activityService;

    public BusinessUnitCommandServiceImpl(
            BusinessUnitRepository businessUnitRepository,
            OrganizationRepository organizationRepository,
            SiteRepository siteRepository,
            OrganizationActivityService activityService
    ) {
        this.businessUnitRepository = businessUnitRepository;
        this.organizationRepository = organizationRepository;
        this.siteRepository = siteRepository;
        this.activityService = activityService;
    }

    @Override
    @Transactional
    public BusinessUnit handle(CreateBusinessUnitCommand command) {

        validateOrganization(command.organizationId());

        validateSite(
                command.organizationId(),
                command.siteId()
        );

        var unit = new BusinessUnit(
                command.organizationId(),
                command.siteId(),
                command.name(),
                command.code(),
                command.responsible(),
                command.description(),
                command.active()
        );

        var saved = businessUnitRepository.save(unit);

        activityService.register(
                saved.getOrganizationId(),
                "BUSINESS_UNIT_CREATED",
                "Added business unit: " + saved.getName()
        );

        return saved;
    }

    @Override
    @Transactional
    public BusinessUnit handle(UpdateBusinessUnitCommand command) {

        var unit = findOwnedBusinessUnit(
                command.organizationId(),
                command.businessUnitId()
        );

        validateSite(
                command.organizationId(),
                command.siteId()
        );

        unit.updateInformation(
                command.siteId(),
                command.name(),
                command.code(),
                command.responsible(),
                command.description(),
                command.active()
        );

        var saved = businessUnitRepository.save(unit);

        activityService.register(
                saved.getOrganizationId(),
                "BUSINESS_UNIT_UPDATED",
                "Updated business unit: " + saved.getName()
        );

        return saved;
    }

    @Override
    @Transactional
    public void handle(DeleteBusinessUnitCommand command) {

        var unit = findOwnedBusinessUnit(
                command.organizationId(),
                command.businessUnitId()
        );

        if (unit.getEmissionSourceCount() > 0) {
            throw new IllegalArgumentException(
                    "Cannot delete a business unit with emission sources"
            );
        }

        businessUnitRepository.deleteById(unit.getId());
        activityService.register(
                unit.getOrganizationId(),
                "BUSINESS_UNIT_DELETED",
                "Deleted business unit: " + unit.getName()
        );
    }

    private void validateOrganization(Long organizationId) {

        validateId(organizationId);

        organizationRepository.findById(organizationId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Organization not found: " + organizationId
                ));
    }

    private void validateSite(
            Long organizationId,
            Long siteId
    ) {
        validateId(siteId);

        siteRepository.findById(siteId)
                .filter(site ->
                        organizationId.equals(site.getOrganizationId())
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Site not found: " + siteId
                ));
    }

    private BusinessUnit findOwnedBusinessUnit(
            Long organizationId,
            Long businessUnitId
    ) {
        validateOrganization(organizationId);
        validateId(businessUnitId);

        return businessUnitRepository.findById(businessUnitId)
                .filter(unit ->
                        organizationId.equals(unit.getOrganizationId())
                )
                .orElseThrow(() -> new NoSuchElementException(
                        "Business unit not found: " + businessUnitId
                ));
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "A valid ID is required"
            );
        }
    }
}
