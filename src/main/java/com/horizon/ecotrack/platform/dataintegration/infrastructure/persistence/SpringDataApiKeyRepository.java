package com.horizon.ecotrack.platform.dataintegration.infrastructure.persistence;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataApiKeyRepository extends JpaRepository<ApiKey, String> {
    Optional<ApiKey> findByKeyHash(String keyHash);
    List<ApiKey> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
}
