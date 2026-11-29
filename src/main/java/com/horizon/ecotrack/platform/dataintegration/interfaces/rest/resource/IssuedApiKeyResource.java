package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.application.IssuedApiKey;

/** A new API key with its secret value. This is the only response that contains {@code key}. */
public record IssuedApiKeyResource(ApiKeyResource apiKey, String key) {
    public static IssuedApiKeyResource from(IssuedApiKey issued) {
        return new IssuedApiKeyResource(ApiKeyResource.from(issued.apiKey()), issued.key());
    }
}
