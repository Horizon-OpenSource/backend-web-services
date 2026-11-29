package com.horizon.ecotrack.platform.iam.domain.model.aggregates;

import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.time.Instant;
import java.util.Locale;

/**
 * Aggregate representing an EcoTrack user account.
 */
@Entity
@Table(
        name = "user_accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_user_accounts_email",
                        columnNames = "email"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false, length = 254)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "organization_id")
    private Long organizationId;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Role role;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    public UserAccount(
            String fullName,
            String email,
            String passwordHash
    ) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name is required"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash is required"
            );
        }

        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
        this.organizationId = null;
        this.role = null;
        this.active = true;
        this.createdAt = Instant.now();
    }

    public void assignOrganization(
            Long organizationId,
            Role role
    ) {
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException(
                    "A valid organization ID is required"
            );
        }

        if (role == null) {
            throw new IllegalArgumentException(
                    "Role is required"
            );
        }

        if (this.organizationId != null
                && !this.organizationId.equals(organizationId)) {
            throw new IllegalStateException(
                    "User already belongs to another organization"
            );
        }

        this.organizationId = organizationId;
        this.role = role;
    }

    public void changePassword(String passwordHash) {

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "Password hash is required"
            );
        }

        this.passwordHash = passwordHash;
    }

    public void changeRole(Role role) {

        if (role == null || organizationId == null) {
            throw new IllegalArgumentException(
                    "A valid organization and role are required"
            );
        }

        this.role = role;
    }

    public void deactivate() {
        this.active = false;
    }
}