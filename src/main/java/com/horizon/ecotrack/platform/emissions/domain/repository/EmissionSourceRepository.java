package com.horizon.ecotrack.platform.emissions.domain.repository;

import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionSource;
import java.util.List;
import java.util.Optional;

/** Persistence port for the emission source aggregate. */
public interface EmissionSourceRepository {
    Optional<EmissionSource> findById(String id);

    /**
     * Lists sources that match every non-null filter.
     *
     * @param organizationId organization that owns the sources, or null for all
     * @param scope GHG Protocol scope, or null for all
     * @param facilityId facility of the organization, or null for all
     */
    List<EmissionSource> findAll(Long organizationId, EmissionScope scope, String facilityId);

    EmissionSource save(EmissionSource source);
    void delete(EmissionSource source);
}
