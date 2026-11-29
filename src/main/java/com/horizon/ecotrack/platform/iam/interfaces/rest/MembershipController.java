package com.horizon.ecotrack.platform.iam.interfaces.rest;

import com.horizon.ecotrack.platform.iam.application.internal.services.AccountView;
import com.horizon.ecotrack.platform.iam.application.internal.services.MembershipService;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.horizon.ecotrack.platform.iam.infrastructure.email.EmailDeliveryException;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/iam")
@Tag(name = "Identity and Access Management")
public class MembershipController {

    private final MembershipService service;

    public MembershipController(
            MembershipService service
    ) {
        this.service = service;
    }

    @GetMapping("/users")
    @Operation(summary = "List users in the administrator organization")
    public List<AccountView> listUsers(
            @AuthenticationPrincipal AccountView account
    ) {

        return service.listUsers(
                account.id()
        );
    }

    @PostMapping("/invitations")
    @Operation(summary = "Invite a user to the organization")
    public ResponseEntity<Void> invite(
            @AuthenticationPrincipal AccountView account,
            @Valid @RequestBody InvitationRequest request
    ) {

        try {

            service.invite(
                    account.id(),
                    request.email(),
                    request.role()
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .build();

        } catch (EmailDeliveryException exception) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Email delivery is currently unavailable"
            );
        }
    }

    @PostMapping("/invitations/accept")
    @Operation(summary = "Accept an organization invitation")
    public AccountView accept(
            @AuthenticationPrincipal AccountView account,
            @Valid @RequestBody AcceptInvitationRequest request
    ) {

        return service.acceptInvitation(
                account.id(),
                request.token()
        );
    }

    @PatchMapping("/users/{userId}/role")
    @Operation(summary = "Update a member role")
    public AccountView changeRole(
            @AuthenticationPrincipal AccountView account,
            @PathVariable Long userId,
            @Valid @RequestBody ChangeRoleRequest request
    ) {

        return service.changeRole(
                account.id(),
                userId,
                request.role()
        );
    }

    public record InvitationRequest(

            @NotBlank
            @Email
            @Size(max = 254)
            String email,

            @NotNull
            Role role

    ) {
    }

    public record AcceptInvitationRequest(

            @NotBlank
            @Size(min = 43, max = 43)
            String token

    ) {
    }

    public record ChangeRoleRequest(

            @NotNull
            Role role

    ) {
    }
}