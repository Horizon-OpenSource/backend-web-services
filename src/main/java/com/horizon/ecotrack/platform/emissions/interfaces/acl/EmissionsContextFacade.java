package com.horizon.ecotrack.platform.emissions.interfaces.acl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Published contract of the Emissions Management bounded context.
 * Other bounded contexts read activity data through it, without accessing
 * the Emissions Management repositories.
 */
public interface EmissionsContextFacade {

    /** Activity data of an organization for one reporting period (YYYY-MM). */
    List<ActivityDataSnapshot> activityDataOf(Long organizationId, String period);

    /** One activity data record, if it exists. */
    Optional<ActivityDataSnapshot> activityDataById(String activityDataId);

    /**
     * Read-only view of an activity data record and its emission source.
     *
     * @param scope GHG Protocol scope of the source: SCOPE_1, SCOPE_2 or SCOPE_3
     */
    record ActivityDataSnapshot(String activityDataId, Long organizationId, String emissionSourceId, String sourceName,
                                String facilityName, String scope, String period, BigDecimal quantity, String unit) {}
}
