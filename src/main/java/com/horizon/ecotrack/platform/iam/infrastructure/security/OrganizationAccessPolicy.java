package com.horizon.ecotrack.platform.iam.infrastructure.security;

import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;

import java.util.regex.Pattern;

/**
 * Restricts organization operations by ownership and role.
 */
public final class OrganizationAccessPolicy {

    private static final String ROOT =
            "/api/v1/organizations";

    private static final Pattern ORGANIZATION_PATH =
            Pattern.compile(
                    "^/api/v1/organizations/([1-9][0-9]*)"
                    + "(?:/(?:sites|business-units)"
                    + "(?:/[1-9][0-9]*)?|/activities|/plan)?$"
            );

    private OrganizationAccessPolicy() {
    }

    public static boolean allows(
            AccountView account,
            String method,
            String path
    ) {

        if (account == null) {
            return false;
        }

        if (ROOT.equals(path)) {

            if ("POST".equals(method)) {
                return account.organizationId() == null;
            }

            return "GET".equals(method);
        }

        if (account.organizationId() == null
                || account.role() == null) {
            return false;
        }

        var matcher = ORGANIZATION_PATH.matcher(path);

        if (!matcher.matches()) {
            return false;
        }

        Long requestedOrganizationId;

        try {
            requestedOrganizationId =
                    Long.valueOf(matcher.group(1));

        } catch (NumberFormatException exception) {
            return false;
        }

        if (!account.organizationId()
                .equals(requestedOrganizationId)) {
            return false;
        }

        if (path.endsWith("/plan")) {
            return "PATCH".equals(method) && account.role() == Role.ADMIN;
        }

        if ("GET".equals(method)) {
            return true;
        }

        if (path.endsWith("/activities")) {
            return false;
        }

        return account.role() == Role.ADMIN
                && (
                    "POST".equals(method)
                    || "PUT".equals(method)
                    || "PATCH".equals(method)
                    || "DELETE".equals(method)
                );
    }
}