package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import java.time.Instant;

/** An API key without its secret value. */
public record ApiKeyResource(String id, Long organizationId, String name, String keyPrefix, boolean active,
                             Instant createdAt, Instant lastUsedAt, Instant revokedAt) {
    public static ApiKeyResource from(ApiKey apiKey) {
        return new ApiKeyResource(apiKey.getId(), apiKey.getOrganizationId(), apiKey.getName(), apiKey.getKeyPrefix(),
                apiKey.isActive(), apiKey.getCreatedAt(), apiKey.getLastUsedAt(), apiKey.getRevokedAt());
    }
}
