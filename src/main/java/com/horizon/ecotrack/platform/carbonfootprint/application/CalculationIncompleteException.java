package com.horizon.ecotrack.platform.carbonfootprint.application;

import com.horizon.ecotrack.platform.carbonfootprint.domain.model.PendingIssue;
import java.util.List;

/** The footprint of a period cannot be calculated until every pending issue is solved. */
public class CalculationIncompleteException extends RuntimeException {
    private final String period;
    private final List<PendingIssue> pending;

    public CalculationIncompleteException(String period, List<PendingIssue> pending) {
        super("The footprint of " + period + " cannot be calculated: " + pending.size() + " pending item(s)");
        this.period = period;
        this.pending = List.copyOf(pending);
    }

    public String getPeriod() { return period; }
    public List<PendingIssue> getPending() { return pending; }
}
