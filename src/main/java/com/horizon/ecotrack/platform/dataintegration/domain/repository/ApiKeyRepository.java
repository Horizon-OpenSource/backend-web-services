package com.horizon.ecotrack.platform.dataintegration.domain.repository;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import java.util.List;
import java.util.Optional;

public interface ApiKeyRepository {
    Optional<ApiKey> findById(String id);
    Optional<ApiKey> findByKeyHash(String keyHash);
    /** API keys of an organization, the most recent first. */
    List<ApiKey> findAll(Long organizationId);
    ApiKey save(ApiKey apiKey);
}
