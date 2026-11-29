package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalCarbonFootprintService;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalEmissionsService;
import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ApiKeyRepository;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ImportBatchRepository;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl.CarbonFootprintContextFacade;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory adapters and published contracts used to test Data Integration without a database. */
public final class InMemoryDataIntegration {
    private InMemoryDataIntegration() {}

    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-28T12:00:00Z"), ZoneOffset.UTC);

    public static final class Batches implements ImportBatchRepository {
        private final List<ImportBatch> items = new ArrayList<>();
        public List<ImportBatch> findAll(Long organizationId) {
            return items.stream().filter(b -> b.getOrganizationId().equals(organizationId))
                    .sorted(Comparator.comparing(ImportBatch::getImportedAt).reversed()).toList();
        }
        public ImportBatch save(ImportBatch batch) { items.removeIf(b -> b.getId().equals(batch.getId())); items.add(batch); return batch; }
    }

    public static final class Keys implements ApiKeyRepository {
        private final Map<String, ApiKey> items = new LinkedHashMap<>();
        public Optional<ApiKey> findById(String id) { return Optional.ofNullable(items.get(id)); }
        public Optional<ApiKey> findByKeyHash(String keyHash) {
            return items.values().stream().filter(k -> k.getKeyHash().equals(keyHash)).findFirst();
        }
        public List<ApiKey> findAll(Long organizationId) {
            return items.values().stream().filter(k -> k.getOrganizationId().equals(organizationId)).toList();
        }
        public ApiKey save(ApiKey apiKey) { items.put(apiKey.getId(), apiKey); return apiKey; }
        public List<ApiKey> all() { return List.copyOf(items.values()); }
    }

    /** Stand-in for the published contract of Emissions Management. */
    public static final class Emissions implements EmissionsContextFacade {
        private final Map<String, EmissionSourceSnapshot> sources = new LinkedHashMap<>();
        public final List<ActivityDataSnapshot> registered = new ArrayList<>();
        public final List<String> origins = new ArrayList<>();

        public Emissions source(String id, Long organizationId, String name, String scope) {
            sources.put(id, new EmissionSourceSnapshot(id, organizationId, name, "Lima Plant", scope));
            return this;
        }

        public List<ActivityDataSnapshot> activityDataOf(Long organizationId, String period) {
            return registered.stream().filter(a -> a.organizationId().equals(organizationId) && a.period().equals(period)).toList();
        }

        public Optional<ActivityDataSnapshot> activityDataById(String activityDataId) {
            return registered.stream().filter(a -> a.activityDataId().equals(activityDataId)).findFirst();
        }

        public Optional<EmissionSourceSnapshot> emissionSourceById(String emissionSourceId) {
            return Optional.ofNullable(sources.get(emissionSourceId));
        }

        public String registerActivityData(String emissionSourceId, String period, BigDecimal quantity, String unit, String origin) {
            var source = sources.get(emissionSourceId);
            if (source == null) throw new IllegalArgumentException("Emission source not found");
            String id = "act-" + (registered.size() + 1);
            registered.add(new ActivityDataSnapshot(id, source.organizationId(), emissionSourceId, source.name(),
                    source.facilityName(), source.scope(), period, quantity, unit));
            origins.add(origin);
            return id;
        }
    }

    /** Stand-in for the published contract of Carbon Footprint Calculation. */
    public static final class CarbonFootprint implements CarbonFootprintContextFacade {
        private final List<FootprintResult> results = new ArrayList<>();

        /** Adds a calculated period; the latest added is returned first, like the real facade. */
        public CarbonFootprint add(Long organizationId, String period, String total) {
            results.add(0, new FootprintResult("calc-" + period, organizationId, period, CLOCK.instant(),
                    new BigDecimal(total), new BigDecimal(total), BigDecimal.ZERO, BigDecimal.ZERO));
            return this;
        }

        public Optional<FootprintResult> resultOf(Long organizationId, String period) {
            return results.stream().filter(r -> r.organizationId().equals(organizationId) && r.period().equals(period)).findFirst();
        }

        public List<FootprintResult> resultsOf(Long organizationId) {
            return results.stream().filter(r -> r.organizationId().equals(organizationId)).toList();
        }
    }

    /**
     * Wires the services with in-memory adapters. Organizations 1 and 2 are registered; sources
     * src-boiler and src-grid belong to organization 1 and src-other to organization 2. Organization 1 has
     * calculated footprints for 2026-09 and 2026-10, and organization 2 for 2026-10.
     */
    public static final class Context {
        public final Batches batches = new Batches();
        public final Keys keys = new Keys();
        public final Emissions emissions = new Emissions()
                .source("src-boiler", 1L, "Boiler", "SCOPE_1")
                .source("src-grid", 1L, "Grid electricity", "SCOPE_2")
                .source("src-other", 2L, "Other boiler", "SCOPE_1");
        private final ExternalOrganizationService organizations =
                new ExternalOrganizationService(id -> id != null && (id == 1L || id == 2L));
        public final ActivityImportService imports = new ActivityImportService(batches,
                new ExternalEmissionsService(emissions), organizations, CLOCK);
        public final ApiKeyService apiKeys = new ApiKeyService(keys, organizations, CLOCK);
        public final CarbonFootprint carbonFootprint = new CarbonFootprint()
                .add(1L, "2026-09", "1500")
                .add(1L, "2026-10", "1200")
                .add(2L, "2026-10", "999");
        public final FootprintResultsQueryService footprintResults =
                new FootprintResultsQueryService(new ExternalCarbonFootprintService(carbonFootprint));
    }
}
