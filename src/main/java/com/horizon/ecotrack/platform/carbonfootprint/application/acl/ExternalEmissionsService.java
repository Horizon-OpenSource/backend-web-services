package com.horizon.ecotrack.platform.carbonfootprint.application.acl;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintScope;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer between Carbon Footprint Calculation and Emissions Management.
 * It translates the published activity data of Emissions into the model of this context.
 */
@Service
public class ExternalEmissionsService {

    /** Activity data as Carbon Footprint Calculation needs it. */
    public record ActivityRecord(String activityDataId, Long organizationId, String sourceName, FootprintScope scope,
                                 String period, BigDecimal quantity, String unit) {}

    private final EmissionsContextFacade emissionsContextFacade;

    public ExternalEmissionsService(EmissionsContextFacade emissionsContextFacade) {
        this.emissionsContextFacade = emissionsContextFacade;
    }

    public List<ActivityRecord> activityDataOf(Long organizationId, String period) {
        return emissionsContextFacade.activityDataOf(organizationId, period).stream()
                .map(ExternalEmissionsService::toRecord)
                .toList();
    }

    public Optional<ActivityRecord> activityDataById(String activityDataId) {
        return emissionsContextFacade.activityDataById(activityDataId).map(ExternalEmissionsService::toRecord);
    }

    private static ActivityRecord toRecord(EmissionsContextFacade.ActivityDataSnapshot snapshot) {
        return new ActivityRecord(snapshot.activityDataId(), snapshot.organizationId(), snapshot.sourceName(),
                FootprintScope.valueOf(snapshot.scope()), snapshot.period(), snapshot.quantity(), snapshot.unit());
    }
}
