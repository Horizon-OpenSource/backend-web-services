package com.horizon.ecotrack.platform.emissions.application;

import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionSource;
import com.horizon.ecotrack.platform.emissions.domain.repository.ActivityDataRepository;
import com.horizon.ecotrack.platform.emissions.domain.repository.EmissionSourceRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** In-memory adapters used to test Emissions Management without a database. */
public final class InMemoryEmissionsRepositories {
    private InMemoryEmissionsRepositories() {}

    public static final class Sources implements EmissionSourceRepository {
        private final Map<String, EmissionSource> items = new LinkedHashMap<>();

        @Override public Optional<EmissionSource> findById(String id) { return Optional.ofNullable(items.get(id)); }

        @Override public List<EmissionSource> findAll(Long organizationId, EmissionScope scope, String facilityId) {
            return items.values().stream()
                    .filter(s -> organizationId == null || s.getOrganizationId().equals(organizationId))
                    .filter(s -> scope == null || s.getScope() == scope)
                    .filter(s -> facilityId == null || s.getFacilityId().equals(facilityId))
                    .toList();
        }

        @Override public EmissionSource save(EmissionSource source) { items.put(source.getId(), source); return source; }
        @Override public void delete(EmissionSource source) { items.remove(source.getId()); }
    }

    public static final class Activities implements ActivityDataRepository {
        private final Map<String, ActivityData> items = new LinkedHashMap<>();

        @Override public Optional<ActivityData> findById(String id) { return Optional.ofNullable(items.get(id)); }

        @Override public List<ActivityData> findAll(Long organizationId, String sourceId, String period, EmissionScope scope) {
            return new ArrayList<>(items.values().stream()
                    .filter(a -> organizationId == null || a.getSource().getOrganizationId().equals(organizationId))
                    .filter(a -> sourceId == null || a.getSource().getId().equals(sourceId))
                    .filter(a -> period == null || a.getPeriod().equals(period))
                    .filter(a -> scope == null || a.getSource().getScope() == scope)
                    .toList());
        }

        @Override public boolean existsForSource(String sourceId) {
            return items.values().stream().anyMatch(a -> Objects.equals(a.getSource().getId(), sourceId));
        }

        @Override public ActivityData save(ActivityData data) { items.put(data.getId(), data); return data; }
        @Override public void delete(ActivityData data) { items.remove(data.getId()); }
    }
}
