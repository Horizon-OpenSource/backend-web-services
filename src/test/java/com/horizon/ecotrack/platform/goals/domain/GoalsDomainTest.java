package com.horizon.ecotrack.platform.goals.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.goals.domain.model.GoalIndicator;
import com.horizon.ecotrack.platform.goals.domain.model.GoalStatus;
import com.horizon.ecotrack.platform.goals.domain.model.GoalTarget;
import com.horizon.ecotrack.platform.goals.domain.model.InitiativeStatus;
import com.horizon.ecotrack.platform.goals.domain.model.ReductionGoal;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class GoalsDomainTest {
    private static final LocalDate DATE = LocalDate.of(2027, 12, 31);

    private ReductionGoal goal() {
        return new ReductionGoal(1L, "Reduce 20%", GoalIndicator.TOTAL_EMISSIONS,
                new GoalTarget(new BigDecimal("1000"), new BigDecimal("800"), DATE));
    }

    @Test
    void newGoalIsActiveAndBelongsToItsOrganization() {
        ReductionGoal goal = goal();
        assertThat(goal.getStatus()).isEqualTo(GoalStatus.ACTIVE);
        assertThat(goal.belongsTo(1L)).isTrue();
        assertThat(goal.belongsTo(2L)).isFalse();
    }

    @Test
    void targetMustBeLowerThanTheBaseline() {
        assertThatThrownBy(() -> new GoalTarget(new BigDecimal("1000"), new BigDecimal("1000"), DATE))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("lower");
        assertThatThrownBy(() -> new GoalTarget(BigDecimal.ZERO, BigDecimal.ZERO, DATE))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("baselineValue");
        assertThatThrownBy(() -> new GoalTarget(new BigDecimal("10"), new BigDecimal("5"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("targetDate");
    }

    @Test
    void progressGoesFromBaselineToTarget() {
        ReductionGoal goal = goal();
        assertThat(goal.progress("2026-10", new BigDecimal("1000")).percentage()).isEqualByComparingTo("0");
        assertThat(goal.progress("2026-10", new BigDecimal("900")).percentage()).isEqualByComparingTo("50");
        assertThat(goal.progress("2026-10", new BigDecimal("750")).percentage()).isEqualByComparingTo("100");
        assertThat(goal.progress("2026-10", new BigDecimal("1200")).percentage()).isEqualByComparingTo("0");
    }

    @Test
    void plansAndInitiativesBelongToTheGoal() {
        ReductionGoal goal = goal();
        var plan = goal.createReductionPlan("Energy plan", "LED and HVAC", "Operations");
        assertThat(plan.completionPercentage()).isNull();

        var led = plan.registerInitiative("LED lighting", null, new BigDecimal("100"));
        plan.registerInitiative("HVAC schedule", null, null);
        assertThat(led.getStatus()).isEqualTo(InitiativeStatus.PLANNED);

        led.updateStatus(InitiativeStatus.COMPLETED);
        assertThat(plan.completionPercentage()).isEqualByComparingTo("50");

        goal.removePlan(plan.getId());
        assertThat(goal.getPlans()).isEmpty();
        assertThatThrownBy(() -> goal.createReductionPlan(" ", null, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
