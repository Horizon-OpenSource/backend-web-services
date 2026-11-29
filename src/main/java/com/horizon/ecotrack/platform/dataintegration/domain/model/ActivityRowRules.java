package com.horizon.ecotrack.platform.dataintegration.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Format rules of an activity row. Ownership of the source is checked later, against Emissions Management. */
public final class ActivityRowRules {
    private static final Pattern PERIOD = Pattern.compile("^(?!0000)\\d{4}-(0[1-9]|1[0-2])$");

    private ActivityRowRules() {}

    /** Returns every format problem of the row; an empty list means the row is valid. */
    public static List<String> problemsOf(ActivityRow row) {
        List<String> problems = new ArrayList<>();
        if (blank(row.emissionSourceId())) problems.add("emissionSourceId is required");
        else if (row.emissionSourceId().strip().length() > 36) problems.add("emissionSourceId is too long");
        if (row.period() == null || !PERIOD.matcher(row.period().strip()).matches()) {
            problems.add("period must be a valid YYYY-MM");
        }
        if (row.quantity() == null || row.quantity().signum() <= 0) problems.add("quantity must be a positive number");
        else if (!fitsColumn(row.quantity())) problems.add("quantity must have at most 12 integer and 6 fractional digits");
        if (blank(row.unit())) problems.add("unit is required");
        else if (row.unit().strip().length() > 20) problems.add("unit is too long");
        return problems;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean fitsColumn(BigDecimal value) {
        BigDecimal normalized = value.stripTrailingZeros();
        long integerDigits = Math.max(0L, (long) normalized.precision() - normalized.scale());
        long fractionalDigits = Math.max(0L, (long) normalized.scale());
        return integerDigits <= 12 && fractionalDigits <= 6;
    }
}
