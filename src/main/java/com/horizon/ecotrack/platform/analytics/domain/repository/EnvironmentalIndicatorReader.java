package com.horizon.ecotrack.platform.analytics.domain.repository;

import com.horizon.ecotrack.platform.analytics.domain.model.EnvironmentalIndicator;

import java.util.List;

/**
 * Read port for environmental indicators.
 *
 * @author Javier Tello Murga
 */
public interface EnvironmentalIndicatorReader {

    List<EnvironmentalIndicator> findByOrganizationId(
            Long organizationId
    );
}
