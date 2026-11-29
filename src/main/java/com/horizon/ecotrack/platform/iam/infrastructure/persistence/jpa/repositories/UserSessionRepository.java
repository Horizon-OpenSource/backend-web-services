package com.horizon.ecotrack.platform.iam.infrastructure.persistence.jpa.repositories;

import com.horizon.ecotrack.platform.iam.domain.model.entities.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSessionRepository
        extends JpaRepository<UserSession, String> {

    void deleteAllByUserId(Long userId);
}