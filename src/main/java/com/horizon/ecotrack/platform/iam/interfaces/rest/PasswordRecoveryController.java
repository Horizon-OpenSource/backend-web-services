package com.horizon.ecotrack.platform.iam.interfaces.rest;

import com.horizon.ecotrack.platform.iam.application.internal.services.PasswordRecoveryService;
import com.horizon.ecotrack.platform.iam.infrastructure.email.EmailDeliveryException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Identity and Access Management")
public class PasswordRecoveryController {

    private final PasswordRecoveryService service;

    public PasswordRecoveryController(
            PasswordRecoveryService service
    ) {
        this.service = service;
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password recovery")
    public ResponseEntity<Void> forgotPassword(
            @Valid @RequestBody RecoveryRequest request
    ) {

        try {
            service.requestRecovery(request.email());

        } catch (EmailDeliveryException exception) {
            // Keep a generic response to avoid account enumeration.
            // The failed email transaction is rolled back.
        }

        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using a recovery token")
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ResetRequest request
    ) {

        service.resetPassword(
                request.token(),
                request.newPassword()
        );

        return ResponseEntity.noContent().build();
    }

    public record RecoveryRequest(
            @NotBlank
            @Email
            @Size(max = 254)
            String email
    ) {
    }

    public record ResetRequest(
            @NotBlank
            @Size(min = 43, max = 43)
            String token,

            @NotBlank
            @Size(min = 12, max = 72)
            String newPassword
    ) {
    }
}