package com.horizon.ecotrack.platform.iam.application;

import com.horizon.ecotrack.platform.iam.application.internal.services.SessionService;
import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.domain.model.entities.UserSession;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserSessionRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.security.SessionTokens;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionServiceTest {

    private UserAccountRepository accounts;
    private UserSessionRepository sessions;
    private SessionService service;
    private UserAccount account;

    private static final String PASSWORD =
            "Test-only-password-2026!";

    @BeforeEach
    void setUp() {

        accounts = mock(UserAccountRepository.class);
        sessions = mock(UserSessionRepository.class);

        var encoder = new BCryptPasswordEncoder();

        account = new UserAccount(
                "Test User",
                "test@example.com",
                encoder.encode(PASSWORD)
        );

        ReflectionTestUtils.setField(
                account,
                "id",
                1L
        );

        when(accounts.findLockedByEmail("test@example.com"))
                .thenReturn(Optional.of(account));

        when(accounts.findById(1L))
                .thenReturn(Optional.of(account));

        service = new SessionService(
                accounts,
                sessions,
                encoder
        );
    }

    @Test
    void validCredentialsCreateAHashedSession() {

        var result = service.signIn(
                "test@example.com",
                PASSWORD
        );

        var captor = ArgumentCaptor.forClass(
                UserSession.class
        );

        verify(sessions).save(captor.capture());

        var saved = captor.getValue();

        assertThat(result.accessToken()).hasSize(43);

        assertThat(saved.getTokenHash())
                .isEqualTo(
                        SessionTokens.hash(
                                result.accessToken()
                        )
                )
                .isNotEqualTo(result.accessToken());

        assertThat(result.user().id()).isEqualTo(1L);
        assertThat(result.user().organizationId()).isNull();
    }

    @Test
    void invalidPasswordDoesNotCreateASession() {

        assertThatThrownBy(() ->
                service.signIn(
                        "test@example.com",
                        "incorrect-password"
                )
        ).isInstanceOf(BadCredentialsException.class);

        verifyNoInteractions(sessions);
    }

    @Test
    void validSessionAuthenticatesTheAccount() {

        String token = SessionTokens.generate();
        String hash = SessionTokens.hash(token);

        var session = new UserSession(
                hash,
                1L,
                Instant.now(),
                Instant.now().plusSeconds(3600)
        );

        when(sessions.findById(hash))
                .thenReturn(Optional.of(session));

        assertThat(service.authenticate(token))
                .isPresent();
    }

    @Test
    void expiredSessionIsRejected() {

        String token = SessionTokens.generate();
        String hash = SessionTokens.hash(token);

        var session = new UserSession(
                hash,
                1L,
                Instant.now().minusSeconds(7200),
                Instant.now().minusSeconds(3600)
        );

        when(sessions.findById(hash))
                .thenReturn(Optional.of(session));

        assertThat(service.authenticate(token))
                .isEmpty();
    }

    @Test
    void signOutRevokesTheSession() {

        String token = SessionTokens.generate();

        service.signOut(token);

        verify(sessions).deleteById(
                SessionTokens.hash(token)
        );
    }
}