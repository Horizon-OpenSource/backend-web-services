package com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.iam.domain.model.entities.ActionCode;
import com.horizon.ecotrack.platform.iam.domain.model.valueobjects.ActionCodeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ActionCodeRepository
        extends JpaRepository<ActionCode, String> {

    void deleteAllByAccountIdAndKind(
            Long accountId,
            ActionCodeType kind
    );

    boolean existsByEmailAndOrganizationIdAndKindAndExpiresAtAfter(
            String email,
            Long organizationId,
            ActionCodeType kind,
            Instant now
    );

    @Query("""
            select c.accountId
            from ActionCode c
            where c.tokenHash = :hash
            and c.kind = :kind
            """)
    Optional<Long> findOwner(
            @Param("hash") String hash,
            @Param("kind") ActionCodeType kind
    );
}