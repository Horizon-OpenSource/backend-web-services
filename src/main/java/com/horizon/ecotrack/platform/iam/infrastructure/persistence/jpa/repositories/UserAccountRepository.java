package com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository
        extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserAccount u where u.email = :email")
    Optional<UserAccount> findLockedByEmail(
            @Param("email") String email
    );

    boolean existsByEmail(String email);

    List<UserAccount> findAllByOrganizationId(
            Long organizationId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from UserAccount u where u.id = :id")
    Optional<UserAccount> findLockedById(
            @Param("id") Long id
    );
}