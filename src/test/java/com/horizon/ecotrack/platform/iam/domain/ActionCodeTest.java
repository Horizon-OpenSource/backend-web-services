package com.horizon.ecotrack.platform.iam.domain;

import com.horizon.ecotrack.platform.iam.domain.model.entities.ActionCode;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.ActionCodeType;
import com.horizon.ecotrack.platform.iam.infrastructure.security.SessionTokens;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ActionCodeTest {

    private ActionCode recoveryCode(Instant expiration) {

        return new ActionCode(
                SessionTokens.hash(SessionTokens.generate()),
                ActionCodeType.PASSWORD_RESET,
                1L,
                null,
                "test@example.com",
                null,
                expiration
        );
    }

    @Test
    void activeRecoveryCodeIsValid() {

        assertThat(
                recoveryCode(
                        Instant.now().plusSeconds(1800)
                ).isValidFor(
                        ActionCodeType.PASSWORD_RESET
                )
        ).isTrue();
    }

    @Test
    void expiredCodeIsRejected() {

        assertThat(
                recoveryCode(
                        Instant.now().minusSeconds(1)
                ).isValidFor(
                        ActionCodeType.PASSWORD_RESET
                )
        ).isFalse();
    }

    @Test
    void recoveryCodeCannotBeUsedAsInvitation() {

        assertThat(
                recoveryCode(
                        Instant.now().plusSeconds(1800)
                ).isValidFor(
                        ActionCodeType.INVITATION
                )
        ).isFalse();
    }
}