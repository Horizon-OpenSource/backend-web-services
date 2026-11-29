package com.horizon.ecotrack.platform.goals.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/** Invariants shared by the Goals and Reduction Plans domain. */
public final class GoalRules {
    private GoalRules() {}

    public static String text(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        String normalized = value.strip();
        if (normalized.length() > maxLength) throw new IllegalArgumentException(field + " is too long");
        return normalized;
    }

    public static String optionalText(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) return null;
        return text(value, field, maxLength);
    }

    public static BigDecimal amount(BigDecimal value, String field, boolean allowZero) {
        if (value == null) throw new IllegalArgumentException(field + " is required");
        if (value.signum() < 0 || (!allowZero && value.signum() == 0)) {
            throw new IllegalArgumentException(field + " must be " + (allowZero ? "zero or positive" : "positive"));
        }
        if (value.stripTrailingZeros().scale() > 6) throw new IllegalArgumentException(field + " has more than 6 decimals");
        return value;
    }

    public static Long positiveId(Long value, String field) {
        if (value == null || value <= 0) throw new IllegalArgumentException(field + " must be a positive number");
        return value;
    }

    public static <T> T required(T value, String field) {
        if (Objects.isNull(value)) throw new IllegalArgumentException(field + " is required");
        return value;
    }
}
