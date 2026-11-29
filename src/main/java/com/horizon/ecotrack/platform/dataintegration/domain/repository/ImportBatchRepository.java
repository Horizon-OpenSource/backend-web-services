package com.horizon.ecotrack.platform.dataintegration.domain.repository;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import java.util.List;

public interface ImportBatchRepository {
    /** Import batches of an organization, the most recent first. */
    List<ImportBatch> findAll(Long organizationId);
    ImportBatch save(ImportBatch batch);
}
