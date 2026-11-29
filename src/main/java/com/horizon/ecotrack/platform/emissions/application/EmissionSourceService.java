package com.horizon.ecotrack.platform.emissions.application;

import com.horizon.ecotrack.platform.emissions.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionRules;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionSource;
import com.horizon.ecotrack.platform.emissions.domain.repository.ActivityDataRepository;
import com.horizon.ecotrack.platform.emissions.domain.repository.EmissionSourceRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmissionSourceService {
    private final EmissionSourceRepository sources;
    private final ActivityDataRepository activities;
    private final ExternalOrganizationService organizations;

    public EmissionSourceService(EmissionSourceRepository sources, ActivityDataRepository activities,
                                 ExternalOrganizationService organizations) {
        this.sources = sources;
        this.activities = activities;
        this.organizations = organizations;
    }

    @Transactional(readOnly = true)
    public List<EmissionSource> list(Long organizationId, EmissionScope scope, String facilityId) {
        Long validOrganizationId = organizationId == null ? null : EmissionRules.positiveId(organizationId, "organizationId");
        String validFacilityId = facilityId == null ? null : EmissionRules.text(facilityId, "facilityId", 128);
        return sources.findAll(validOrganizationId, scope, validFacilityId);
    }

    @Transactional(readOnly = true)
    public EmissionSource get(String id) {
        return sources.findById(id).orElseThrow(() -> new ResourceNotFoundException("Emission source not found"));
    }

    @Transactional
    public EmissionSource create(Long organizationId, String facilityId, String facilityName, String name, String type,
                                 EmissionScope scope) {
        organizations.ensureOrganizationExists(EmissionRules.positiveId(organizationId, "organizationId"));
        return sources.save(new EmissionSource(organizationId, facilityId, facilityName, name, type, scope));
    }

    @Transactional
    public EmissionSource update(String id, Long organizationId, String facilityId, String facilityName, String name,
                                 String type, EmissionScope scope) {
        EmissionSource source = get(id);
        if (!source.belongsTo(organizationId)) {
            throw new IllegalArgumentException("organizationId cannot be changed");
        }
        source.changeDetails(facilityId, facilityName, name, type, scope);
        return sources.save(source);
    }

    @Transactional
    public void delete(String id) {
        EmissionSource source = get(id);
        if (activities.existsForSource(id)) throw new ResourceConflictException("Delete associated activity data first");
        sources.delete(source);
    }
}
