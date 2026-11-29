package com.horizon.ecotrack.platform.goals.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.goals.domain.model.GoalIndicator;
import com.horizon.ecotrack.platform.goals.domain.model.GoalStatus;
import com.horizon.ecotrack.platform.goals.domain.model.InitiativeStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReductionGoalServiceTest {
    private static final LocalDate DATE = LocalDate.of(2027, 12, 31);
    private InMemoryGoals.Context context;

    @BeforeEach
    void setUp() { context = new InMemoryGoals.Context(); }

    private GoalWithProgress register(Long organizationId, GoalIndicator indicator) {
        return context.service.register(organizationId, "Reduce emissions", indicator,
                new BigDecimal("1000"), new BigDecimal("800"), DATE);
    }

    @Test
    void registersGoalsOnlyForExistingOrganizationsWithFutureDates() {
        assertThat(register(1L, GoalIndicator.TOTAL_EMISSIONS).goal().getStatus()).isEqualTo(GoalStatus.ACTIVE);
        assertThatThrownBy(() -> register(9L, GoalIndicator.TOTAL_EMISSIONS)).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> context.service.register(1L, "Old", GoalIndicator.SCOPE_1, BigDecimal.TEN, BigDecimal.ONE,
                LocalDate.of(2026, 11, 28))).isInstanceOf(IllegalArgumentException.class).hasMessageContaining("future");
    }

    @Test
    void listsOnlyTheGoalsOfTheOrganization() {
        register(1L, GoalIndicator.TOTAL_EMISSIONS);
        register(1L, GoalIndicator.SCOPE_2);
        register(2L, GoalIndicator.SCOPE_1);
        assertThat(context.service.list(1L)).hasSize(2);
        assertThat(context.service.list(2L)).hasSize(1);
    }

    @Test
    void progressUsesTheLatestFootprintOfTheGoalIndicator() {
        var total = register(1L, GoalIndicator.TOTAL_EMISSIONS).goal();
        var scope2 = register(1L, GoalIndicator.SCOPE_2).goal();
        assertThat(context.service.get(total.getId()).progress()).isNull();

        context.carbonFootprint.add(1L, "2026-09", "1000", "400", "500", "100")
                .add(1L, "2026-10", "900", "300", "450", "150");

        var totalProgress = context.service.get(total.getId()).progress();
        assertThat(totalProgress.period()).isEqualTo("2026-10");
        assertThat(totalProgress.currentValue()).isEqualByComparingTo("900");
        assertThat(totalProgress.percentage()).isEqualByComparingTo("50");
        assertThat(context.service.get(scope2.getId()).progress().currentValue()).isEqualByComparingTo("450");
    }

    @Test
    void editsUpdatesStatusAndDeletesGoals() {
        String id = register(1L, GoalIndicator.TOTAL_EMISSIONS).goal().getId();
        context.service.edit(id, "Reduce 30%", GoalIndicator.SCOPE_1, new BigDecimal("1000"), new BigDecimal("700"), DATE);
        assertThat(context.service.get(id).goal().getName()).isEqualTo("Reduce 30%");
        assertThatThrownBy(() -> context.service.edit(id, "Bad", GoalIndicator.SCOPE_1, new BigDecimal("100"),
                new BigDecimal("200"), DATE)).isInstanceOf(IllegalArgumentException.class);

        context.service.updateStatus(id, GoalStatus.AT_RISK);
        assertThat(context.service.get(id).goal().getStatus()).isEqualTo(GoalStatus.AT_RISK);

        context.service.delete(id);
        assertThatThrownBy(() -> context.service.get(id)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void managesPlansAndInitiatives() {
        String id = register(1L, GoalIndicator.TOTAL_EMISSIONS).goal().getId();
        var goal = context.service.createReductionPlan(id, "Energy plan", "LED", "Operations").goal();
        String planId = goal.getPlans().get(0).getId();

        goal = context.service.registerInitiative(id, planId, "LED lighting", null, new BigDecimal("50")).goal();
        String initiativeId = goal.getPlans().get(0).getInitiatives().get(0).getId();
        goal = context.service.updateInitiativeStatus(id, planId, initiativeId, InitiativeStatus.COMPLETED).goal();
        assertThat(goal.getPlans().get(0).completionPercentage()).isEqualByComparingTo("100");

        assertThatThrownBy(() -> context.service.registerInitiative(id, "missing", "X", null, null))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> context.service.removeInitiative(id, planId, "missing"))
                .isInstanceOf(ResourceNotFoundException.class);

        context.service.removeInitiative(id, planId, initiativeId);
        goal = context.service.removeReductionPlan(id, planId).goal();
        assertThat(goal.getPlans()).isEmpty();
    }
}
