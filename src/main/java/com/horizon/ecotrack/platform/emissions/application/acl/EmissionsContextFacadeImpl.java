package com.horizon.ecotrack.platform.emissions.application.acl;

import com.horizon.ecotrack.platform.emissions.application.ActivityDataService;
import com.horizon.ecotrack.platform.emissions.application.EmissionSourceService;
import com.horizon.ecotrack.platform.emissions.application.ResourceNotFoundException;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityOrigin;
import java.math.BigDecimal;
import java.util.Locale;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implements the Emissions Management facade using its own application services. */
@Service
public class EmissionsContextFacadeImpl implements EmissionsContextFacade {

    private final ActivityDataService activityDataService;
    private final EmissionSourceService emissionSourceService;

    public EmissionsContextFacadeImpl(ActivityDataService activityDataService, EmissionSourceService emissionSourceService) {
        this.activityDataService = activityDataService;
        this.emissionSourceService = emissionSourceService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivityDataSnapshot> activityDataOf(Long organizationId, String period) {
        return activityDataService.list(organizationId, null, period, null).stream()
                .map(EmissionsContextFacadeImpl::toSnapshot)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ActivityDataSnapshot> activityDataById(String activityDataId) {
        try {
            return Optional.of(toSnapshot(activityDataService.get(activityDataId)));
        } catch (ResourceNotFoundException notFound) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmissionSourceSnapshot> emissionSourceById(String emissionSourceId) {
        try {
            var source = emissionSourceService.get(emissionSourceId);
            return Optional.of(new EmissionSourceSnapshot(source.getId(), source.getOrganizationId(), source.getName(),
                    source.getFacilityName(), source.getScope().name()));
        } catch (ResourceNotFoundException notFound) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional
    public String registerActivityData(String emissionSourceId, String period, BigDecimal quantity, String unit,
                                       String origin) {
        ActivityOrigin validOrigin = origin == null ? null : ActivityOrigin.valueOf(origin.strip().toUpperCase(Locale.ROOT));
        if (validOrigin == ActivityOrigin.MANUAL) {
            throw new IllegalArgumentException("Manual activity data is registered through Emissions Management");
        }
        try {
            return activityDataService.create(emissionSourceId, period, quantity, unit, validOrigin).getId();
        } catch (ResourceNotFoundException notFound) {
            throw new IllegalArgumentException(notFound.getMessage());
        }
    }

    private static ActivityDataSnapshot toSnapshot(ActivityData activity) {
        var source = activity.getSource();
        return new ActivityDataSnapshot(activity.getId(), source.getOrganizationId(), source.getId(), source.getName(),
                source.getFacilityName(), source.getScope().name(), activity.getPeriod(), activity.getQuantity(),
                activity.getUnit());
    }
}
