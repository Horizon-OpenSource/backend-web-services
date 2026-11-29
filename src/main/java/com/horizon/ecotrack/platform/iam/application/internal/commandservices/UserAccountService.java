package com.horizon.ecotrack.platform.iam.application.internal.commandservices;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserAccountService {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(
            UserAccountRepository repository,
            PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserAccount register(
            String fullName,
            String email,
            String password
    ) {

        if (fullName == null
                || fullName.isBlank()
                || fullName.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "A valid full name is required"
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required"
            );
        }

        String normalizedEmail = email.trim()
                .toLowerCase(Locale.ROOT);

        if (normalizedEmail.length() > 254
                || !normalizedEmail.matches(
                        "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                )) {
            throw new IllegalArgumentException(
                    "Invalid email address"
            );
        }

        validatePassword(password);

        if (repository.existsByEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                    "Unable to register the account"
            );
        }

        var user = new UserAccount(
                fullName,
                normalizedEmail,
                passwordEncoder.encode(password)
        );

        return repository.save(user);
    }

    private void validatePassword(String password) {

        if (password == null || password.length() < 12) {
            throw new IllegalArgumentException(
                    "Password must contain at least 12 characters"
            );
        }

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {
            throw new IllegalArgumentException(
                    "Password exceeds the supported length"
            );
        }
    }
}