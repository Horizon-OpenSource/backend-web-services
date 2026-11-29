package com.horizon.ecotrack.platform.iam.infrastructure.security;

import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;

import com.horizon.ecotrack.platform.analytics.domain.repository.SustainabilityReportRepository;
import com.horizon.ecotrack.platform.carbonfootprint.domain.repository.FootprintCalculationRepository;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ApiKeyRepository;
import com.horizon.ecotrack.platform.emissions.domain.repository.ActivityDataRepository;
import com.horizon.ecotrack.platform.emissions.domain.repository.EmissionSourceRepository;
import com.horizon.ecotrack.platform.goals.domain.repository.ReductionGoalRepository;
import com.horizon.ecotrack.platform.organization.domain.repositories.SiteRepository;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("tenantAccess")
@Transactional(readOnly = true)
public class TenantAccess {

    private final EmissionSourceRepository sources;
    private final ActivityDataRepository activities;
    private final FootprintCalculationRepository calculations;
    private final ReductionGoalRepository goals;
    private final SustainabilityReportRepository reports;
    private final ApiKeyRepository keys;
    private final SiteRepository sites;

    public TenantAccess(
            EmissionSourceRepository sources,
            ActivityDataRepository activities,
            FootprintCalculationRepository calculations,
            ReductionGoalRepository goals,
            SustainabilityReportRepository reports,
            ApiKeyRepository keys,
            SiteRepository sites
    ) {
        this.sources = sources;
        this.activities = activities;
        this.calculations = calculations;
        this.goals = goals;
        this.reports = reports;
        this.keys = keys;
        this.sites = sites;
    }

    private AccountView currentAccount() {

        var authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {
            return null;
        }

        if (authentication.getPrincipal()
                instanceof AccountView account) {
            return account;
        }

        return null;
    }

    public boolean member() {

        var account = currentAccount();

        return account != null
                && account.organizationId() != null
                && account.role() != null;
    }

    public boolean owns(Long organizationId) {

        var account = currentAccount();

        return member()
                && organizationId != null
                && organizationId.equals(
                        account.organizationId()
                );
    }

    public boolean source(String sourceId) {

        return member()
                && sourceId != null
                && sources.findById(sourceId)
                .map(source ->
                        owns(source.getOrganizationId())
                )
                .orElse(false);
    }

    public boolean activity(String activityId) {

        return member()
                && activityId != null
                && activities.findById(activityId)
                .map(activity ->
                        owns(
                                activity.getSource()
                                        .getOrganizationId()
                        )
                )
                .orElse(false);
    }

    public boolean calculation(String calculationId) {

        if (!member() || calculationId == null) {
            return false;
        }

        String organizationId = String.valueOf(
                currentAccount().organizationId()
        );

        return calculations.findById(calculationId)
                .map(calculation ->
                        organizationId.equals(
                                calculation.getOrganizationId()
                        )
                )
                .orElse(false);
    }

    public boolean goal(String goalId) {

        return member()
                && goalId != null
                && goals.findById(goalId)
                .map(goal ->
                        owns(goal.getOrganizationId())
                )
                .orElse(false);
    }

    public boolean report(Long reportId) {

        return member()
                && reportId != null
                && reports.findById(reportId)
                .map(report ->
                        owns(report.getOrganizationId())
                )
                .orElse(false);
    }

    public boolean apiKey(String keyId) {

        return member()
                && keyId != null
                && keys.findById(keyId)
                .map(key ->
                        owns(key.getOrganizationId())
                )
                .orElse(false);
    }

    public boolean facility(String facilityId) {

        if (!member() || facilityId == null) {
            return false;
        }

        try {

            Long id = Long.valueOf(facilityId);

            return sites.findById(id)
                    .map(site ->
                            owns(site.getOrganizationId())
                    )
                    .orElse(false);

        } catch (NumberFormatException exception) {
            return false;
        }
    }
}