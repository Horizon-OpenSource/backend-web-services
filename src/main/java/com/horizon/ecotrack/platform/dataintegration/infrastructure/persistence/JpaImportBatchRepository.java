package com.horizon.ecotrack.platform.dataintegration.infrastructure.persistence;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import com.horizon.ecotrack.platform.dataintegration.domain.repository.ImportBatchRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
class JpaImportBatchRepository implements ImportBatchRepository {
    private final SpringDataImportBatchRepository data;
    JpaImportBatchRepository(SpringDataImportBatchRepository data) { this.data = data; }
    @Override public List<ImportBatch> findAll(Long organizationId) { return data.findByOrganizationIdOrderByImportedAtDesc(organizationId); }
    @Override public ImportBatch save(ImportBatch batch) { return data.save(batch); }
}
