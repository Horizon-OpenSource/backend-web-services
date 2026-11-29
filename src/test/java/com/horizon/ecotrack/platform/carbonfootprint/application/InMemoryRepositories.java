package com.horizon.ecotrack.platform.carbonfootprint.application;

import com.horizon.ecotrack.platform.carbonfootprint.application.acl.ExternalEmissionsService;
import com.horizon.ecotrack.platform.carbonfootprint.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.EmissionFactor;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintCalculation;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintScope;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.EmissionFactorRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FactorAssignmentRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FootprintCalculationRepository;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory adapters and published contracts used to test Carbon Footprint Calculation. */
public final class InMemoryRepositories {
    private InMemoryRepositories() {}

    public static class Factors implements EmissionFactorRepository {
        private final Map<String, EmissionFactor> store = new LinkedHashMap<>();
        public Optional<EmissionFactor> findById(String id) { return Optional.ofNullable(store.get(id)); }
        public List<EmissionFactor> findAll(FootprintScope scope) {
            return store.values().stream().filter(f -> scope == null || f.getScope() == scope).toList();
        }
        public EmissionFactor save(EmissionFactor factor) { store.put(factor.getId(), factor); return factor; }
        public void delete(EmissionFactor factor) { store.remove(factor.getId()); }
    }

    public static class Calculations implements FootprintCalculationRepository {
        private final Map<String, FootprintCalculation> store = new LinkedHashMap<>();
        public Optional<FootprintCalculation> findById(String id) { return Optional.ofNullable(store.get(id)); }
        public List<FootprintCalculation> findAll(String organizationId, String period) {
            List<FootprintCalculation> found = new ArrayList<>(store.values().stream()
                    .filter(c -> c.getOrganizationId().equals(organizationId))
                    .filter(c -> period == null || c.getPeriod().value().equals(period)).toList());
            found.sort(Comparator.comparing(FootprintCalculation::getCalculatedAt).reversed());
            return found;
        }
        public FootprintCalculation save(FootprintCalculation calculation) { store.put(calculation.getId(), calculation); return calculation; }
        public void delete(FootprintCalculation calculation) { store.remove(calculation.getId()); }
    }

    public static class Assignments implements FactorAssignmentRepository {
        private final Map<String, FactorAssignment> store = new LinkedHashMap<>();
        public Optional<FactorAssignment> findByActivityDataId(String activityDataId) {
            return store.values().stream().filter(a -> a.getActivityDataId().equals(activityDataId)).findFirst();
        }
        public List<FactorAssignment> findAll(Long organizationId) {
            return store.values().stream().filter(a -> a.getOrganizationId().equals(organizationId)).toList();
        }
        public boolean existsForFactor(String emissionFactorId) {
            return store.values().stream().anyMatch(a -> a.getEmissionFactorId().equals(emissionFactorId));
        }
        public FactorAssignment save(FactorAssignment assignment) { store.put(assignment.getId(), assignment); return assignment; }
        public void delete(FactorAssignment assignment) { store.remove(assignment.getId()); }
    }

    /** Stand-in for the published contract of Emissions Management. */
    public static class Emissions implements EmissionsContextFacade {
        private final List<ActivityDataSnapshot> activities = new ArrayList<>();

        public Emissions add(String id, Long organizationId, String sourceName, String scope, String period,
                             String quantity, String unit) {
            activities.add(new ActivityDataSnapshot(id, organizationId, "src-" + id, sourceName, "Lima Plant", scope,
                    period, new BigDecimal(quantity), unit));
            return this;
        }

        public List<ActivityDataSnapshot> activityDataOf(Long organizationId, String period) {
            return activities.stream()
                    .filter(a -> a.organizationId().equals(organizationId) && a.period().equals(period)).toList();
        }

        public Optional<ActivityDataSnapshot> activityDataById(String activityDataId) {
            return activities.stream().filter(a -> a.activityDataId().equals(activityDataId)).findFirst();
        }

        /** Not used by Carbon Footprint Calculation. */
        public Optional<EmissionSourceSnapshot> emissionSourceById(String emissionSourceId) {
            return Optional.empty();
        }

        /** Not used by Carbon Footprint Calculation. */
        public String registerActivityData(String emissionSourceId, String period, BigDecimal quantity, String unit,
                                           String origin) {
            throw new UnsupportedOperationException("Carbon Footprint Calculation does not register activity data");
        }
    }

    /** Wires every service of the bounded context with in-memory adapters. Organization 1 is registered. */
    public static final class Context {
        public final Factors factors = new Factors();
        public final Calculations calculations = new Calculations();
        public final Assignments assignments = new Assignments();
        public final Emissions emissions = new Emissions();
        public final EmissionFactorService factorService = new EmissionFactorService(factors, assignments);
        public final FactorAssignmentService assignmentService =
                new FactorAssignmentService(assignments, factors, new ExternalEmissionsService(emissions));
        public final FootprintCalculationService calculationService = new FootprintCalculationService(
                calculations, factors, assignments, new ExternalEmissionsService(emissions),
                new ExternalOrganizationService(id -> id != null && id == 1L));
    }
}
