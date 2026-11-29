package com.horizon.ecotrack.platform.emissions.interfaces.rest.resource;

import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.ActivityOrigin;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Activity data together with the organization, facility and scope of its source,
 * so consumers such as Carbon Footprint Calculation do not need a second request.
 */
public record ActivityDataResponse(String id, Long organizationId, String emissionSourceId, String sourceName,
                                   String facilityName, EmissionScope scope, String period, BigDecimal quantity, String unit,
                                   ActivityOrigin origin, Instant recordedAt) {
    public static ActivityDataResponse from(ActivityData activity) {
        var source = activity.getSource();
        return new ActivityDataResponse(activity.getId(), source.getOrganizationId(), source.getId(), source.getName(),
                source.getFacilityName(), source.getScope(), activity.getPeriod(), activity.getQuantity(), activity.getUnit(),
                activity.getOrigin(), activity.getRecordedAt());
    }
}
