package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ApiKeyRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues, lists, revokes and checks the API keys that external business systems use. */
@Service
public class ApiKeyService {
    private static final String KEY_START = "eco_";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ApiKeyRepository apiKeys;
    private final ExternalOrganizationService organizations;
    private final Clock clock;

    @Autowired
    public ApiKeyService(ApiKeyRepository apiKeys, ExternalOrganizationService organizations) {
        this(apiKeys, organizations, Clock.systemUTC());
    }

    public ApiKeyService(ApiKeyRepository apiKeys, ExternalOrganizationService organizations, Clock clock) {
        this.apiKeys = apiKeys;
        this.organizations = organizations;
        this.clock = clock;
    }

    /** Creates a key; only its hash is stored, so the returned value cannot be recovered later. */
    @Transactional
    public IssuedApiKey issue(Long organizationId, String name) {
        organizations.ensureOrganizationExists(organizationId);
        byte[] secret = new byte[32];
        RANDOM.nextBytes(secret);
        String key = KEY_START + Base64.getUrlEncoder().withoutPadding().encodeToString(secret);
        ApiKey apiKey = apiKeys.save(new ApiKey(organizationId, name, key.substring(0, 12), hash(key), clock.instant()));
        return new IssuedApiKey(apiKey, key);
    }

    @Transactional(readOnly = true)
    public List<ApiKey> list(Long organizationId) {
        organizations.ensureOrganizationExists(organizationId);
        return apiKeys.findAll(organizationId);
    }

    @Transactional
    public ApiKey revoke(String apiKeyId) {
        ApiKey apiKey = apiKeys.findById(apiKeyId).orElseThrow(() -> new ResourceNotFoundException("API key not found"));
        apiKey.revoke(clock.instant());
        return apiKeys.save(apiKey);
    }

    /** Returns the active key that matches the value, or throws {@link InvalidApiKeyException}. */
    @Transactional
    public ApiKey authenticate(String key) {
        if (key == null || key.isBlank()) throw new InvalidApiKeyException();
        ApiKey apiKey = apiKeys.findByKeyHash(hash(key.strip())).filter(ApiKey::isActive)
                .orElseThrow(InvalidApiKeyException::new);
        apiKey.markUsed(clock.instant());
        return apiKeys.save(apiKey);
    }

    static String hash(String key) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(key.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is not available", unavailable);
        }
    }
}
