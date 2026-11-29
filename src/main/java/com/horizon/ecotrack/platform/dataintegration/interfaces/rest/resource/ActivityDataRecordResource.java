package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalEmissionsService.ActivityRecord;
import java.math.BigDecimal;

public record ActivityDataRecordResource(String activityDataId, String emissionSourceId, String sourceName,
                                         String facilityName, String scope, String period, BigDecimal quantity,
                                         String unit) {
    public static ActivityDataRecordResource from(ActivityRecord r) {
        return new ActivityDataRecordResource(r.activityDataId(), r.emissionSourceId(), r.sourceName(), r.facilityName(),
                r.scope(), r.period(), r.quantity(), r.unit());
    }
}
