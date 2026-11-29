package com.horizon.ecotrack.platform.organization.application.queryservices;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSitesByOrganizationIdQuery;
import com.horizon.ecotrack.platform.organization.domain.model.queries.GetSiteByIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Query operations for organization sites.
 *
 * @author Javier Tello Murga
 */
public interface SiteQueryService {

    List<Site> handle(GetSitesByOrganizationIdQuery query);

    Optional<Site> handle(GetSiteByIdQuery query);
}
