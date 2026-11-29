package com.horizon.ecotrack.platform.iam.application.internal.services;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.domain.model.entities.UserSession;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserSessionRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.security.SessionTokens;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

@Service
public class SessionService {

    private final UserAccountRepository accounts;
    private final UserSessionRepository sessions;
    private final PasswordEncoder encoder;
    private final String dummyHash;

    public SessionService(
            UserAccountRepository accounts,
            UserSessionRepository sessions,
            PasswordEncoder encoder
    ) {
        this.accounts = accounts;
        this.sessions = sessions;
        this.encoder = encoder;
        this.dummyHash = encoder.encode(SessionTokens.generate());
    }

    @Transactional
    public SignInResult signIn(
            String email,
            String password
    ) {

        if (email == null || password == null
                || password.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw invalidCredentials();
        }

        var account = accounts.findLockedByEmail(
                email.trim().toLowerCase(Locale.ROOT)
        );

        String passwordHash = account
                .map(UserAccount::getPasswordHash)
                .orElse(dummyHash);

        boolean matches = encoder.matches(
                password,
                passwordHash
        );

        if (account.isEmpty()
                || !matches
                || !account.get().isActive()) {

            throw invalidCredentials();
        }

        String token = SessionTokens.generate();

        Instant now = Instant.now();
        Instant expiresAt = now.plus(
                8,
                ChronoUnit.HOURS
        );

        sessions.save(
                new UserSession(
                        SessionTokens.hash(token),
                        account.get().getId(),
                        now,
                        expiresAt
                )
        );

        return new SignInResult(
                token,
                "Bearer",
                expiresAt,
                AccountView.from(account.get())
        );
    }

    @Transactional(readOnly = true)
    public Optional<AccountView> authenticate(
            String token
    ) {

        if (!SessionTokens.isValidFormat(token)) {
            return Optional.empty();
        }

        return sessions
                .findById(SessionTokens.hash(token))
                .filter(session -> !session.isExpired())
                .flatMap(session ->
                        accounts.findById(
                                session.getUserId()
                        )
                )
                .filter(UserAccount::isActive)
                .map(AccountView::from);
    }

    @Transactional
    public void signOut(String token) {

        if (SessionTokens.isValidFormat(token)) {

            sessions.deleteById(
                    SessionTokens.hash(token)
            );
        }
    }

    private BadCredentialsException invalidCredentials() {

        return new BadCredentialsException(
                "Invalid email or password"
        );
    }

    public record SignInResult(
            String accessToken,
            String tokenType,
            Instant expiresAt,
            AccountView user
    ) {
    }
}