package com.horizon.ecotrack.platform.iam.interfaces.rest;

import com.horizon.ecotrack.platform.iam.application.internal.commandservices.UserAccountService;
import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;
import com.horizon.ecotrack.platform.iam.application.internal.services.SessionService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Identity and Access Management")
public class AuthController {

    private final UserAccountService accounts;
    private final SessionService sessions;

    public AuthController(
            UserAccountService accounts,
            SessionService sessions
    ) {

        this.accounts = accounts;
        this.sessions = sessions;
    }

    @PostMapping("/sign-up")
    @Operation(summary = "Register a user account")
    public ResponseEntity<AccountView> signUp(
            @Valid @RequestBody SignUpRequest request
    ) {

        try {

            var account = accounts.register(
                    request.fullName(),
                    request.email(),
                    request.password()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(AccountView.from(account));

        } catch (IllegalArgumentException
                 | DataIntegrityViolationException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to register the account"
            );
        }
    }

    @PostMapping("/sign-in")
    @Operation(summary = "Authenticate a user")
    public ResponseEntity<SessionService.SignInResult> signIn(
            @Valid @RequestBody SignInRequest request
    ) {

        try {

            return ResponseEntity.ok(
                    sessions.signIn(
                            request.email(),
                            request.password()
                    )
            );

        } catch (BadCredentialsException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }
    }

    @GetMapping("/me")
    @Operation(summary = "Get the authenticated account")
    public AccountView me(
            @AuthenticationPrincipal AccountView account
    ) {

        return account;
    }

    @PostMapping("/sign-out")
    @Operation(summary = "Revoke the current session")
    public ResponseEntity<Void> signOut(
            @RequestHeader("Authorization")
            String authorization
    ) {

        sessions.signOut(
                authorization.substring(7)
        );

        return ResponseEntity.noContent().build();
    }

    public record SignUpRequest(

            @NotBlank
            @Size(max = 150)
            String fullName,

            @NotBlank
            @Email
            @Size(max = 254)
            String email,

            @NotBlank
            @Size(min = 12, max = 72)
            String password

    ) {
    }

    public record SignInRequest(

            @NotBlank
            @Email
            @Size(max = 254)
            String email,

            @NotBlank
            @Size(max = 72)
            String password

    ) {
    }
}