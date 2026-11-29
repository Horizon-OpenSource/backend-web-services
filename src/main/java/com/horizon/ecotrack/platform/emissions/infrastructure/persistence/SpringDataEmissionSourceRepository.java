package com.horizon.ecotrack.platform.emissions.infrastructure.persistence;

import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionSource;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataEmissionSourceRepository extends JpaRepository<EmissionSource, String> {

    @Query("""
            select s from EmissionSource s
            where (:organizationId is null or s.organizationId = :organizationId)
              and (:scope is null or s.scope = :scope)
              and (:facilityId is null or s.facilityId = :facilityId)
            order by s.createdAt
            """)
    List<EmissionSource> search(@Param("organizationId") Long organizationId,
                                @Param("scope") EmissionScope scope,
                                @Param("facilityId") String facilityId);
}
