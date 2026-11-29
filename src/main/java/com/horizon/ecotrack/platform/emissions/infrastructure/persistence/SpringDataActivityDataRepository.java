package com.horizon.ecotrack.platform.emissions.infrastructure.persistence;

import com.horizon.ecotrack.platform.emissions.domain.model.ActivityData;
import com.horizon.ecotrack.platform.emissions.domain.model.EmissionScope;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataActivityDataRepository extends JpaRepository<ActivityData, String> {

    /** Loads the emission source too, because responses include its name, scope and organization. */
    @Override
    @EntityGraph(attributePaths = "source")
    Optional<ActivityData> findById(String id);

    @Query("""
            select a from ActivityData a join fetch a.source s
            where (:organizationId is null or s.organizationId = :organizationId)
              and (:sourceId is null or s.id = :sourceId)
              and (:period is null or a.period = :period)
              and (:scope is null or s.scope = :scope)
            order by a.period desc, a.recordedAt
            """)
    List<ActivityData> search(@Param("organizationId") Long organizationId,
                              @Param("sourceId") String sourceId,
                              @Param("period") String period,
                              @Param("scope") EmissionScope scope);

    boolean existsBySource_Id(String sourceId);
}
