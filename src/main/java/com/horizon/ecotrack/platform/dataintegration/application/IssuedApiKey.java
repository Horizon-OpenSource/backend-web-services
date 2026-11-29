package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;

/** A new API key and its secret value, which is returned only once. */
public record IssuedApiKey(ApiKey apiKey, String key) {}
