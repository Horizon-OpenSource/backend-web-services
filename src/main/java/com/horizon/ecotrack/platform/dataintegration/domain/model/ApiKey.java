package com.horizon.ecotrack.platform.dataintegration.domain.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Aggregate root of a key that lets an external business system send or consult the activity data of
 * one organization. Only the SHA-256 hash of the key is stored; the key itself is shown once, when it is issued.
 */
@Entity
@Table(name = "api_keys", uniqueConstraints = @UniqueConstraint(name = "uk_api_key_hash", columnNames = "key_hash"))
public class ApiKey {
    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(name = "organization_id", nullable = false, updatable = false)
    private Long organizationId;
    @Column(nullable = false, length = 80)
    private String name;
    /** First characters of the key, so the user can recognise it without seeing it. */
    @Column(name = "key_prefix", nullable = false, length = 12, updatable = false)
    private String keyPrefix;
    @Column(name = "key_hash", nullable = false, length = 64, updatable = false)
    private String keyHash;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "last_used_at")
    private Instant lastUsedAt;
    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected ApiKey() {}

    public ApiKey(Long organizationId, String name, String keyPrefix, String keyHash, Instant createdAt) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("organizationId must be a positive number");
        }
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is required");
        if (name.strip().length() > 80) throw new IllegalArgumentException("name is too long");
        if (keyPrefix == null || keyPrefix.isBlank() || keyPrefix.length() > 12) {
            throw new IllegalArgumentException("keyPrefix is invalid");
        }
        if (keyHash == null || !keyHash.matches("[0-9a-f]{64}")) throw new IllegalArgumentException("keyHash must be a SHA-256 hash");
        if (createdAt == null) throw new IllegalArgumentException("createdAt is required");
        this.id = UUID.randomUUID().toString();
        this.organizationId = organizationId;
        this.name = name.strip();
        this.keyPrefix = keyPrefix;
        this.keyHash = keyHash;
        this.createdAt = createdAt;
    }

    public boolean isActive() { return revokedAt == null; }

    /** A revoked key can no longer be used; revoking twice keeps the first date. */
    public void revoke(Instant when) {
        if (revokedAt == null) revokedAt = when;
    }

    public void markUsed(Instant when) {
        if (!isActive()) throw new IllegalStateException("A revoked API key cannot be used");
        lastUsedAt = when;
    }

    public String getId() { return id; }
    public Long getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getKeyPrefix() { return keyPrefix; }
    public String getKeyHash() { return keyHash; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUsedAt() { return lastUsedAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
