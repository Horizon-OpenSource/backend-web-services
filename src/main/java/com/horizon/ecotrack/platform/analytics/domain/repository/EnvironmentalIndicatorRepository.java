package com.horizon.ecotrack.platform.analytics.domain.repository;

import com.horizon.ecotrack.platform.analytics.domain.model.EnvironmentalIndicator;

public interface EnvironmentalIndicatorRepository
        extends EnvironmentalIndicatorReader {

    EnvironmentalIndicator save(
            EnvironmentalIndicator indicator
    );

    long count();
}