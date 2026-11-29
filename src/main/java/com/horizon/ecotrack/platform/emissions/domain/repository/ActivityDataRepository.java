package com.horizon.ecotrack.platform.emissions.domain.repository;

import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import java.util.List;
import java.util.Optional;

/** Persistence port for activity records. */
public interface ActivityDataRepository {
    Optional<ActivityData> findById(String id);

    /**
     * Lists activity data that match every non-null filter.
     *
     * @param organizationId organization that owns the emission source, or null for all
     * @param sourceId emission source, or null for all
     * @param period reporting period in YYYY-MM format, or null for all
     * @param scope scope of the emission source, or null for all
     */
    List<ActivityData> findAll(Long organizationId, String sourceId, String period, EmissionScope scope);

    boolean existsForSource(String sourceId);
    ActivityData save(ActivityData data);
    void delete(ActivityData data);
}
