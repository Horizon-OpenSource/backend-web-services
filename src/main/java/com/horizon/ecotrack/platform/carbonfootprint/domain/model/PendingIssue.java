package com.horizon.ecotrack.platform.carbonfootprint.domain.model;

/**
 * Something that prevents the footprint of a period from being calculated (US-34).
 * The calculation is all-or-nothing, so every pending issue is reported together.
 */
public record PendingIssue(Reason reason, String activityDataId, String sourceName) {

    public enum Reason { NO_ACTIVITY_DATA, MISSING_FACTOR, INCOMPATIBLE_FACTOR }

    public static PendingIssue noActivityData() {
        return new PendingIssue(Reason.NO_ACTIVITY_DATA, null, null);
    }
}
