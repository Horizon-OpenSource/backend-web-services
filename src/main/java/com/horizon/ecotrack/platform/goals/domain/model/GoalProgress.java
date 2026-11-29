package com.horizon.ecotrack.platform.goals.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Progress of a goal measured with the latest official result of Carbon Footprint Calculation (US-40).
 * 0% means the emissions are still at (or above) the baseline; 100% means the target was reached.
 */
public record GoalProgress(String period, BigDecimal currentValue, BigDecimal percentage) {

    public static GoalProgress of(GoalTarget target, String period, BigDecimal current) {
        BigDecimal baseline = target.getBaselineValue();
        BigDecimal goal = target.getTargetValue();
        BigDecimal percentage;
        if (current.compareTo(goal) <= 0) {
            percentage = BigDecimal.valueOf(100);
        } else if (current.compareTo(baseline) >= 0) {
            percentage = BigDecimal.ZERO;
        } else {
            percentage = baseline.subtract(current).multiply(BigDecimal.valueOf(100))
                    .divide(baseline.subtract(goal), 1, RoundingMode.HALF_UP);
        }
        return new GoalProgress(period, current, percentage.setScale(1, RoundingMode.HALF_UP));
    }
}
