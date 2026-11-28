package com.horizon.ecotrack.platform.emissions.application.acl;

import com.horizon.ecotrack.platform.emissions.application.ActivityDataService;
import com.horizon.ecotrack.platform.emissions.application.ResourceNotFoundException;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implements the Emissions Management facade using its own application services. */
@Service
public class EmissionsContextFacadeImpl implements EmissionsContextFacade {

    private final ActivityDataService activityDataService;

    public EmissionsContextFacadeImpl(ActivityDataService activityDataService) {
        this.activityDataService = activityDataService;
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

    private static ActivityDataSnapshot toSnapshot(ActivityData activity) {
        var source = activity.getSource();
        return new ActivityDataSnapshot(activity.getId(), source.getOrganizationId(), source.getId(), source.getName(),
                source.getFacilityName(), source.getScope().name(), activity.getPeriod(), activity.getQuantity(),
                activity.getUnit());
    }
}
