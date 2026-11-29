package com.horizon.ecotrack.platform.goals.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Measurable target of a goal (US-21): emissions of the baseline, emissions to reach and the date
 * to reach them. Values are in kgCO2e and the target must be lower than the baseline.
 */
@Embeddable
public class GoalTarget {
    public static final String UNIT = "kgCO2e";

    @Column(name = "baseline_kg_co2e", nullable = false, precision = 20, scale = 6)
    private BigDecimal baselineValue;
    @Column(name = "target_kg_co2e", nullable = false, precision = 20, scale = 6)
    private BigDecimal targetValue;
    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    protected GoalTarget() {}

    public GoalTarget(BigDecimal baselineValue, BigDecimal targetValue, LocalDate targetDate) {
        this.baselineValue = GoalRules.amount(baselineValue, "baselineValue", false);
        this.targetValue = GoalRules.amount(targetValue, "targetValue", true);
        this.targetDate = GoalRules.required(targetDate, "targetDate");
        if (this.targetValue.compareTo(this.baselineValue) >= 0) {
            throw new IllegalArgumentException("targetValue must be lower than baselineValue");
        }
    }

    public BigDecimal getBaselineValue() { return baselineValue; }
    public BigDecimal getTargetValue() { return targetValue; }
    public LocalDate getTargetDate() { return targetDate; }
}
