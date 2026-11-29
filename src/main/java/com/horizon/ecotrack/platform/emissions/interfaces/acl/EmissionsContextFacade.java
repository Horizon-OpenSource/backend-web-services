package com.horizon.ecotrack.platform.emissions.interfaces.acl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Published contract of the Emissions Management bounded context.
 * Other bounded contexts read and register activity data through it, without accessing
 * the Emissions Management repositories.
 */
public interface EmissionsContextFacade {

    /** Activity data of an organization for one reporting period (YYYY-MM). */
    List<ActivityDataSnapshot> activityDataOf(Long organizationId, String period);

    /** One activity data record, if it exists. */
    Optional<ActivityDataSnapshot> activityDataById(String activityDataId);

    /** One emission source, if it exists. Used to check that a source belongs to an organization. */
    Optional<EmissionSourceSnapshot> emissionSourceById(String emissionSourceId);

    /**
     * Registers activity data that comes from outside the Emissions Management screens.
     * The data is validated with the same rules as the manual registration.
     *
     * @param origin CSV or API
     * @return the identifier of the registered activity data
     * @throws IllegalArgumentException when the data breaks a rule or the source does not exist
     */
    String registerActivityData(String emissionSourceId, String period, BigDecimal quantity, String unit, String origin);

    /**
     * Read-only view of an activity data record and its emission source.
     *
     * @param scope GHG Protocol scope of the source: SCOPE_1, SCOPE_2 or SCOPE_3
     */
    record ActivityDataSnapshot(String activityDataId, Long organizationId, String emissionSourceId, String sourceName,
                                String facilityName, String scope, String period, BigDecimal quantity, String unit) {}

    /**
     * Read-only view of an emission source.
     *
     * @param scope GHG Protocol scope of the source: SCOPE_1, SCOPE_2 or SCOPE_3
     */
    record EmissionSourceSnapshot(String emissionSourceId, Long organizationId, String name, String facilityName,
                                  String scope) {}
}
