package com.horizon.ecotrack.platform.iam.application.internal.services;

import com.horizon.ecotrack.platform.iam.domain.model.entities.ActionCode;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.ActionCodeType;
import com.horizon.ecotrack.platform.iam.infrastructure.email.EmailGateway;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.ActionCodeRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserSessionRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.security.SessionTokens;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Service
public class PasswordRecoveryService {

    private final UserAccountRepository accounts;
    private final ActionCodeRepository codes;
    private final UserSessionRepository sessions;
    private final PasswordEncoder encoder;
    private final EmailGateway emailGateway;

    public PasswordRecoveryService(
            UserAccountRepository accounts,
            ActionCodeRepository codes,
            UserSessionRepository sessions,
            PasswordEncoder encoder,
            EmailGateway emailGateway
    ) {
        this.accounts = accounts;
        this.codes = codes;
        this.sessions = sessions;
        this.encoder = encoder;
        this.emailGateway = emailGateway;
    }

    @Transactional
    public void requestRecovery(String email) {

        String normalized =
                email.trim().toLowerCase(Locale.ROOT);

        var account = accounts.findLockedByEmail(normalized)
                .filter(user -> user.isActive());

        if (account.isEmpty()) {
            return;
        }

        var user = account.get();

        codes.deleteAllByAccountIdAndKind(
                user.getId(),
                ActionCodeType.PASSWORD_RESET
        );

        String token = SessionTokens.generate();

        codes.save(
                new ActionCode(
                        SessionTokens.hash(token),
                        ActionCodeType.PASSWORD_RESET,
                        user.getId(),
                        null,
                        user.getEmail(),
                        null,
                        Instant.now().plus(
                                30,
                                ChronoUnit.MINUTES
                        )
                )
        );

        emailGateway.sendPasswordReset(
                user.getEmail(),
                token
        );
    }

    @Transactional
    public void resetPassword(
            String token,
            String newPassword
    ) {

        if (!SessionTokens.isValidFormat(token)) {
            throw invalidToken();
        }

        if (newPassword == null
                || newPassword.length() < 12
                || newPassword.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid password length"
            );
        }

        String hash = SessionTokens.hash(token);

        Long userId = codes.findOwner(
                hash,
                ActionCodeType.PASSWORD_RESET
        ).orElseThrow(this::invalidToken);

        var user = accounts.findLockedById(userId)
                .filter(account -> account.isActive())
                .orElseThrow(this::invalidToken);

        codes.findById(hash)
                .filter(code -> code.isValidFor(
                        ActionCodeType.PASSWORD_RESET
                ))
                .filter(code -> userId.equals(
                        code.getAccountId()
                ))
                .orElseThrow(this::invalidToken);

        user.changePassword(
                encoder.encode(newPassword)
        );

        accounts.save(user);

        codes.deleteAllByAccountIdAndKind(
                userId,
                ActionCodeType.PASSWORD_RESET
        );

        sessions.deleteAllByUserId(userId);
    }

    private ResponseStatusException invalidToken() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired recovery token"
        );
    }
}