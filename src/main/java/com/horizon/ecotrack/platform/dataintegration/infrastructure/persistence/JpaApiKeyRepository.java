package com.horizon.ecotrack.platform.dataintegration.infrastructure.persistence;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ApiKeyRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaApiKeyRepository implements ApiKeyRepository {
    private final SpringDataApiKeyRepository data;
    JpaApiKeyRepository(SpringDataApiKeyRepository data) { this.data = data; }
    @Override public Optional<ApiKey> findById(String id) { return data.findById(id); }
    @Override public Optional<ApiKey> findByKeyHash(String keyHash) { return data.findByKeyHash(keyHash); }
    @Override public List<ApiKey> findAll(Long organizationId) { return data.findByOrganizationIdOrderByCreatedAtDesc(organizationId); }
    @Override public ApiKey save(ApiKey apiKey) { return data.save(apiKey); }
}
