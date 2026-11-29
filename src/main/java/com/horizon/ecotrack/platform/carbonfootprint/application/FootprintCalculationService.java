package com.horizon.ecotrack.platform.carbonfootprint.application;

import com.horizon.ecotrack.platform.carbonfootprint.application.acl.ExternalEmissionsService;
import com.horizon.ecotrack.platform.carbonfootprint.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.ActivityLine;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.ActivityQuantity;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.EmissionFactor;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FactorAssignment;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintCalculation;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.PendingIssue;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.ReportingPeriod;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.EmissionFactorRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FactorAssignmentRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FootprintCalculationRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Official carbon footprint calculation (US-34 to US-37). The backend reads the activity data
 * from Emissions Management, applies the selected factors and keeps every calculation as history.
 */
@Service
public class FootprintCalculationService {
    private final FootprintCalculationRepository calculations;
    private final EmissionFactorRepository factors;
    private final FactorAssignmentRepository assignments;
    private final ExternalEmissionsService emissions;
    private final ExternalOrganizationService organizations;

    public FootprintCalculationService(FootprintCalculationRepository calculations, EmissionFactorRepository factors,
                                       FactorAssignmentRepository assignments, ExternalEmissionsService emissions,
                                       ExternalOrganizationService organizations) {
        this.calculations = calculations;
        this.factors = factors;
        this.assignments = assignments;
        this.emissions = emissions;
        this.organizations = organizations;
    }

    /**
     * Calculates a period. It is all-or-nothing: when a record has no factor or an incompatible
     * one, nothing is saved and every pending item is reported.
     */
    @Transactional
    public FootprintCalculation calculate(CalculateFootprintCommand command) {
        Long organizationId = validOrganization(command.organizationId());
        ReportingPeriod period = ReportingPeriod.of(command.period());
        organizations.ensureOrganizationExists(organizationId);

        var activities = emissions.activityDataOf(organizationId, period.value());
        if (activities.isEmpty()) {
            throw new CalculationIncompleteException(period.value(), List.of(PendingIssue.noActivityData()));
        }

        Map<String, FactorAssignment> assignmentByActivity = assignments.findAll(organizationId).stream()
                .collect(Collectors.toMap(FactorAssignment::getActivityDataId, Function.identity()));
        Map<String, EmissionFactor> factorCache = new LinkedHashMap<>();
        List<PendingIssue> pending = new ArrayList<>();
        List<ActivityLine> lines = new ArrayList<>();

        for (var activity : activities) {
            FactorAssignment assignment = assignmentByActivity.get(activity.activityDataId());
            EmissionFactor factor = assignment == null ? null : factorCache.computeIfAbsent(
                    assignment.getEmissionFactorId(), id -> factors.findById(id).orElse(null));
            if (factor == null) {
                pending.add(new PendingIssue(PendingIssue.Reason.MISSING_FACTOR, activity.activityDataId(), activity.sourceName()));
            } else if (!factor.isCompatibleWith(activity.scope(), activity.unit())) {
                pending.add(new PendingIssue(PendingIssue.Reason.INCOMPATIBLE_FACTOR, activity.activityDataId(), activity.sourceName()));
            } else {
                lines.add(new ActivityLine(activity.activityDataId(), activity.sourceName(), activity.scope(),
                        new ActivityQuantity(activity.quantity(), activity.unit()), factor));
            }
        }
        if (!pending.isEmpty()) {
            throw new CalculationIncompleteException(period.value(), pending);
        }
        return calculations.save(FootprintCalculation.calculate(String.valueOf(organizationId), period, lines));
    }

    /** Every calculation of an organization, newest first, optionally for one period. */
    @Transactional(readOnly = true)
    public List<FootprintCalculation> list(Long organizationId, String period) {
        return calculations.findAll(key(organizationId), period == null ? null : ReportingPeriod.of(period).value());
    }

    @Transactional(readOnly = true)
    public FootprintCalculation get(String id) {
        return calculations.findById(id).orElseThrow(() -> new ResourceNotFoundException("Footprint calculation not found"));
    }

    /** Latest calculation of a period (US-35, US-36). */
    @Transactional(readOnly = true)
    public FootprintCalculation resultsOf(Long organizationId, String period) {
        return calculations.findAll(key(organizationId), ReportingPeriod.of(period).value()).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No calculation found for period " + period));
    }

    /** Latest calculation of each calculated period, most recent period first (US-37). */
    @Transactional(readOnly = true)
    public List<FootprintCalculation> latestByPeriod(Long organizationId) {
        Map<String, FootprintCalculation> latest = new LinkedHashMap<>();
        calculations.findAll(key(organizationId), null)
                .forEach(calculation -> latest.putIfAbsent(calculation.getPeriod().value(), calculation));
        return latest.values().stream()
                .sorted((a, b) -> b.getPeriod().value().compareTo(a.getPeriod().value()))
                .toList();
    }

    /** Every calculation of an organization, newest first, including recalculations (US-37). */
    @Transactional(readOnly = true)
    public List<FootprintCalculation> history(Long organizationId) {
        return calculations.findAll(key(organizationId), null);
    }

    @Transactional
    public void delete(String id) { calculations.delete(get(id)); }

    private static Long validOrganization(Long organizationId) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("organizationId must be a positive number");
        }
        return organizationId;
    }

    private static String key(Long organizationId) {
        return String.valueOf(validOrganization(organizationId));
    }
}
