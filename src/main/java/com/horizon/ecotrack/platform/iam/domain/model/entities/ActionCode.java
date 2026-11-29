package com.horizon.ecotrack.platform.iam.domain.model.entities;

import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.ActionCodeType;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.time.Instant;

@Entity
@Table(
        name = "iam_action_codes",
        indexes = {
                @Index(
                        name = "idx_action_codes_account",
                        columnList = "account_id"
                ),
                @Index(
                        name = "idx_action_codes_email",
                        columnList = "email"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ActionCode {

    @Id
    @Column(length = 64)
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ActionCodeType kind;

    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(nullable = false, length = 254)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Role role;

    @Column(nullable = false)
    private Instant expiresAt;

    public ActionCode(
            String tokenHash,
            ActionCodeType kind,
            Long accountId,
            Long organizationId,
            String email,
            Role role,
            Instant expiresAt
    ) {
        this.tokenHash = tokenHash;
        this.kind = kind;
        this.accountId = accountId;
        this.organizationId = organizationId;
        this.email = email;
        this.role = role;
        this.expiresAt = expiresAt;
    }

    public boolean isValidFor(ActionCodeType expectedKind) {
        return kind == expectedKind
                && expiresAt.isAfter(Instant.now());
    }
}