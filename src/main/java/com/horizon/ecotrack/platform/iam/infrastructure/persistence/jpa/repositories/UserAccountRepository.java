package com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.iam.domain.model.aggregates.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository
        extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);

    boolean existsByEmail(String email);

    List<UserAccount> findAllByOrganizationId(
            Long organizationId
    );
}