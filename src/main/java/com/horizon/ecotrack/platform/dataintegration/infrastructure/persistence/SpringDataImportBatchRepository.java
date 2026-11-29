package com.horizon.ecotrack.platform.dataintegration.infrastructure.persistence;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataImportBatchRepository extends JpaRepository<ImportBatch, String> {
    List<ImportBatch> findByOrganizationIdOrderByImportedAtDesc(Long organizationId);
}
