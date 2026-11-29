package com.horizon.ecotrack.platform.dataintegration.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApiKeyServiceTest {
    private InMemoryDataIntegration.Context context;

    @BeforeEach
    void setUp() { context = new InMemoryDataIntegration.Context(); }

    @Test
    void storesOnlyTheHashOfTheIssuedKey() {
        var issued = context.apiKeys.issue(1L, "ERP");

        assertThat(issued.key()).startsWith("eco_").hasSizeGreaterThan(40);
        assertThat(issued.apiKey().getKeyPrefix()).isEqualTo(issued.key().substring(0, 12));
        assertThat(context.keys.all()).allSatisfy(key -> {
            assertThat(key.getKeyHash()).hasSize(64).isNotEqualTo(issued.key());
            assertThat(key.getKeyHash()).isEqualTo(ApiKeyService.hash(issued.key()));
        });
        assertThat(context.apiKeys.issue(1L, "BI tool").key()).isNotEqualTo(issued.key());
        assertThat(context.apiKeys.list(1L)).hasSize(2);
        assertThat(context.apiKeys.list(2L)).isEmpty();
    }

    @Test
    void onlyActiveKeysAuthenticate() {
        var issued = context.apiKeys.issue(1L, "ERP");

        var authenticated = context.apiKeys.authenticate(issued.key());
        assertThat(authenticated.getOrganizationId()).isEqualTo(1L);
        assertThat(authenticated.getLastUsedAt()).isEqualTo(InMemoryDataIntegration.CLOCK.instant());

        assertThatThrownBy(() -> context.apiKeys.authenticate("eco_unknown")).isInstanceOf(InvalidApiKeyException.class);
        assertThatThrownBy(() -> context.apiKeys.authenticate(null)).isInstanceOf(InvalidApiKeyException.class);

        context.apiKeys.revoke(issued.apiKey().getId());
        assertThatThrownBy(() -> context.apiKeys.authenticate(issued.key())).isInstanceOf(InvalidApiKeyException.class);
        assertThatThrownBy(() -> context.apiKeys.revoke("missing")).isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> context.apiKeys.issue(9L, "ERP")).isInstanceOf(ResourceNotFoundException.class);
    }
}
