package com.horizon.ecotrack.platform.goals.application;

import com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl.CarbonFootprintContextFacade;
import com.horizon.ecotrack.platform.goals.application.acl.ExternalCarbonFootprintService;
import com.horizon.ecotrack.platform.goals.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import com.horizon.ecotrack.platform.goals.domain.repository.ReductionGoalRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory adapters and published contracts used to test Goals and Reduction Plans. */
public final class InMemoryGoals {
    private InMemoryGoals() {}

    /** Tests run as if today were 2026-11-28. */
    public static final Clock CLOCK = Clock.fixed(Instant.parse("2026-11-28T12:00:00Z"), ZoneOffset.UTC);

    public static final class Goals implements ReductionGoalRepository {
        private final Map<String, ReductionGoal> store = new LinkedHashMap<>();
        public Optional<ReductionGoal> findById(String id) { return Optional.ofNullable(store.get(id)); }
        public List<ReductionGoal> findAll(Long organizationId) {
            return store.values().stream().filter(goal -> goal.getOrganizationId().equals(organizationId)).toList();
        }
        public ReductionGoal save(ReductionGoal goal) { store.put(goal.getId(), goal); return goal; }
        public void delete(ReductionGoal goal) { store.remove(goal.getId()); }
    }

    /** Stand-in for the published contract of Carbon Footprint Calculation. */
    public static final class CarbonFootprint implements CarbonFootprintContextFacade {
        private final List<FootprintResult> results = new ArrayList<>();

        /** Adds a calculated period; the latest added is returned first, like the real facade. */
        public CarbonFootprint add(Long organizationId, String period, String total, String scope1, String scope2, String scope3) {
            results.add(0, new FootprintResult("calc-" + period, organizationId, period, Instant.now(),
                    new BigDecimal(total), new BigDecimal(scope1), new BigDecimal(scope2), new BigDecimal(scope3)));
            return this;
        }

        public Optional<FootprintResult> resultOf(Long organizationId, String period) {
            return results.stream().filter(r -> r.organizationId().equals(organizationId) && r.period().equals(period)).findFirst();
        }

        public List<FootprintResult> resultsOf(Long organizationId) {
            return results.stream().filter(r -> r.organizationId().equals(organizationId)).toList();
        }
    }

    /** Wires the service with in-memory adapters. Organizations 1 and 2 are registered. */
    public static final class Context {
        public final Goals goals = new Goals();
        public final CarbonFootprint carbonFootprint = new CarbonFootprint();
        public final ReductionGoalService service = new ReductionGoalService(goals,
                new ExternalOrganizationService(id -> id != null && (id == 1L || id == 2L)),
                new ExternalCarbonFootprintService(carbonFootprint), CLOCK);
    }
}
