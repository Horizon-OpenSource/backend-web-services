package com.horizon.ecotrack.platform.iam.application.internal.services;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import com.horizon.ecotrack.platform.iam.domain.model.entities.ActionCode;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.ActionCodeType;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.Role;
import com.horizon.ecotrack.platform.iam.infrastructure.email.EmailGateway;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.ActionCodeRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories.UserAccountRepository;
import com.horizon.ecotrack.platform.iam.infrastructure.security.SessionTokens;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
public class MembershipService {

    private final UserAccountRepository accounts;
    private final ActionCodeRepository codes;
    private final EmailGateway emailGateway;

    public MembershipService(
            UserAccountRepository accounts,
            ActionCodeRepository codes,
            EmailGateway emailGateway
    ) {
        this.accounts = accounts;
        this.codes = codes;
        this.emailGateway = emailGateway;
    }

    @Transactional
    public void invite(
            Long administratorId,
            String email,
            Role role
    ) {

        var admin = requireAdministrator(
                administratorId
        );

        validateAssignableRole(role);

        String normalized =
                email.trim().toLowerCase(Locale.ROOT);

        var existing = accounts.findByEmail(normalized);

        if (existing.isPresent()
                && (!existing.get().isActive()
                || existing.get().getOrganizationId() != null)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Unable to invite this account"
            );
        }

        if (codes.existsByEmailAndOrganizationIdAndKindAndExpiresAtAfter(
                normalized,
                admin.getOrganizationId(),
                ActionCodeType.INVITATION,
                Instant.now()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An active invitation already exists"
            );
        }

        String token = SessionTokens.generate();

        codes.save(
                new ActionCode(
                        SessionTokens.hash(token),
                        ActionCodeType.INVITATION,
                        null,
                        admin.getOrganizationId(),
                        normalized,
                        role,
                        Instant.now().plus(
                                24,
                                ChronoUnit.HOURS
                        )
                )
        );

        emailGateway.sendInvitation(
                normalized,
                token
        );
    }

    @Transactional
    public AccountView acceptInvitation(
            Long userId,
            String token
    ) {

        if (!SessionTokens.isValidFormat(token)) {
            throw invalidInvitation();
        }

        var user = accounts.findLockedById(userId)
                .filter(account -> account.isActive())
                .orElseThrow(this::invalidInvitation);

        if (user.getOrganizationId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User already belongs to an organization"
            );
        }

        String hash = SessionTokens.hash(token);

        var invitation = codes.findById(hash)
                .filter(code -> code.isValidFor(
                        ActionCodeType.INVITATION
                ))
                .filter(code -> user.getEmail().equals(
                        code.getEmail()
                ))
                .orElseThrow(this::invalidInvitation);

        validateAssignableRole(
                invitation.getRole()
        );

        user.assignOrganization(
                invitation.getOrganizationId(),
                invitation.getRole()
        );

        accounts.save(user);
        codes.delete(invitation);

        return AccountView.from(user);
    }

    @Transactional(readOnly = true)
    public List<AccountView> listUsers(
            Long administratorId
    ) {

        var admin = accounts.findById(administratorId)
                .filter(this::isAdministrator)
                .orElseThrow(this::forbidden);

        return accounts.findAllByOrganizationId(
                        admin.getOrganizationId()
                )
                .stream()
                .map(AccountView::from)
                .toList();
    }

    @Transactional
    public AccountView changeRole(
            Long administratorId,
            Long targetUserId,
            Role newRole
    ) {

        var admin = requireAdministrator(
                administratorId
        );

        validateAssignableRole(newRole);

        var user = accounts.findLockedById(targetUserId)
                .filter(account ->
                        admin.getOrganizationId().equals(
                                account.getOrganizationId()
                        )
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );

        if (user.getRole() == Role.ADMIN) {
            throw forbidden();
        }

        user.changeRole(newRole);

        return AccountView.from(
                accounts.save(user)
        );
    }

    private UserAccount requireAdministrator(Long id) {

        return accounts.findLockedById(id)
                .filter(this::isAdministrator)
                .orElseThrow(this::forbidden);
    }

    private boolean isAdministrator(UserAccount account) {

        return account.isActive()
                && account.getRole() == Role.ADMIN
                && account.getOrganizationId() != null;
    }

    private void validateAssignableRole(Role role) {

        if (role == null || role == Role.ADMIN) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid assignable role"
            );
        }
    }

    private ResponseStatusException forbidden() {

        return new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Access denied"
        );
    }

    private ResponseStatusException invalidInvitation() {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid or expired invitation"
        );
    }
}