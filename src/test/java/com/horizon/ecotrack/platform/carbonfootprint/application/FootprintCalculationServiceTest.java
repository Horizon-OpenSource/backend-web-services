package com.horizon.ecotrack.platform.carbonfootprint.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintScope;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.PendingIssue;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FootprintCalculationServiceTest {
    private InMemoryRepositories.Context context;
    private String gasId;
    private String gridId;

    @BeforeEach
    void setUp() {
        context = new InMemoryRepositories.Context();
        gasId = context.factorService.create("Natural gas", FootprintScope.SCOPE_1, "m3", new BigDecimal("2.0"), "Test").getId();
        gridId = context.factorService.create("Grid electricity", FootprintScope.SCOPE_2, "kWh", new BigDecimal("0.5"), "Test").getId();
        context.emissions
                .add("a1", 1L, "Boiler", "SCOPE_1", "2026-10", "10", "m3")
                .add("a2", 1L, "Grid", "SCOPE_2", "2026-10", "100", "kWh")
                .add("a3", 1L, "Boiler", "SCOPE_1", "2026-09", "5", "m3")
                .add("x1", 2L, "Other org", "SCOPE_1", "2026-10", "999", "m3");
    }

    private CalculateFootprintCommand period(String period) {
        return new CalculateFootprintCommand(1L, period);
    }

    @Test
    void calculatesWithTheActivityDataOfEmissionsAndTheSelectedFactors() {
        context.assignmentService.assign(1L, "a1", gasId);
        context.assignmentService.assign(1L, "a2", gridId);

        var calculation = context.calculationService.calculate(period("2026-10"));

        assertEquals(2, calculation.getItems().size());
        assertEquals(0, new BigDecimal("70").compareTo(calculation.total().kgCo2e()));
        assertEquals(0, new BigDecimal("20").compareTo(calculation.resultFor(FootprintScope.SCOPE_1).total().kgCo2e()));
        assertEquals(0, new BigDecimal("50").compareTo(calculation.resultFor(FootprintScope.SCOPE_2).total().kgCo2e()));
    }

    @Test
    void reportsEveryRecordWithoutAFactorAndSavesNothing() {
        context.assignmentService.assign(1L, "a1", gasId);

        var error = assertThrows(CalculationIncompleteException.class,
                () -> context.calculationService.calculate(period("2026-10")));

        assertEquals(1, error.getPending().size());
        assertEquals(PendingIssue.Reason.MISSING_FACTOR, error.getPending().get(0).reason());
        assertEquals("a2", error.getPending().get(0).activityDataId());
        assertTrue(context.calculationService.history(1L).isEmpty());
    }

    @Test
    void periodWithoutActivityDataCannotBeCalculated() {
        var error = assertThrows(CalculationIncompleteException.class,
                () -> context.calculationService.calculate(period("2026-01")));
        assertEquals(PendingIssue.Reason.NO_ACTIVITY_DATA, error.getPending().get(0).reason());
    }

    @Test
    void onlyCompatibleFactorsCanBeSelected() {
        assertThrows(IllegalArgumentException.class, () -> context.assignmentService.assign(1L, "a1", gridId));
        assertThrows(ResourceNotFoundException.class, () -> context.assignmentService.assign(1L, "x1", gasId));
        assertThrows(ResourceNotFoundException.class, () -> context.assignmentService.assign(1L, "a1", "missing"));
    }

    @Test
    void recalculationsAreKeptInTheHistoryAndResultsUseTheLatest() {
        context.assignmentService.assign(1L, "a1", gasId);
        context.assignmentService.assign(1L, "a2", gridId);
        context.assignmentService.assign(1L, "a3", gasId);
        context.calculationService.calculate(period("2026-09"));
        context.calculationService.calculate(period("2026-10"));
        context.calculationService.calculate(period("2026-10"));

        assertEquals(3, context.calculationService.history(1L).size());
        assertEquals(2, context.calculationService.latestByPeriod(1L).size());
        assertEquals("2026-10", context.calculationService.latestByPeriod(1L).get(0).getPeriod().value());
        assertEquals(0, new BigDecimal("10").compareTo(context.calculationService.resultsOf(1L, "2026-09").total().kgCo2e()));
        assertThrows(ResourceNotFoundException.class, () -> context.calculationService.resultsOf(1L, "2026-01"));
    }

    @Test
    void unknownOrganizationAndInvalidPeriodAreRejected() {
        assertThrows(ResourceNotFoundException.class,
                () -> context.calculationService.calculate(new CalculateFootprintCommand(7L, "2026-10")));
        assertThrows(IllegalArgumentException.class, () -> context.calculationService.calculate(period("bad")));
    }

    @Test
    void factorInUseCannotBeDeleted() {
        context.assignmentService.assign(1L, "a1", gasId);
        assertThrows(ResourceConflictException.class, () -> context.factorService.delete(gasId));
        context.assignmentService.unassign(1L, "a1");
        context.factorService.delete(gasId);
    }
}
