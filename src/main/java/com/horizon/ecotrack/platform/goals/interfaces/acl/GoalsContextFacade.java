package com.horizon.ecotrack.platform.goals.interfaces.acl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Published contract of Goals and Reduction Plans. Analytics &amp; Reports reads the goals and their
 * progress through it, without accessing the Goals and Reduction Plans repositories.
 */
public interface GoalsContextFacade {

    /** Goals of an organization with their latest progress. */
    List<GoalSummary> goalsOf(Long organizationId);

    /**
     * @param indicator TOTAL_EMISSIONS, SCOPE_1, SCOPE_2 or SCOPE_3
     * @param status ACTIVE, AT_RISK or ACHIEVED
     * @param progressPercentage null when no footprint has been calculated yet
     */
    record GoalSummary(String goalId, String name, String indicator, String status, BigDecimal baselineKgCo2e,
                       BigDecimal targetKgCo2e, LocalDate targetDate, BigDecimal progressPercentage) {}
}
