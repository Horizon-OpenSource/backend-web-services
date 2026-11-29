package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import java.time.Instant;
import java.util.List;

public record ImportBatchResource(String id, Long organizationId, String channel, String sourceName, String status,
                                  int totalRows, int acceptedRows, int rejectedRows, List<RowIssueResource> issues,
                                  Instant importedAt) {
    public static ImportBatchResource from(ImportBatch batch) {
        return new ImportBatchResource(batch.getId(), batch.getOrganizationId(), batch.getChannel().name(),
                batch.getSourceName(), batch.getStatus().name(), batch.getTotalRows(), batch.getAcceptedRows(),
                batch.getRejectedRows(), batch.getIssues().stream().map(RowIssueResource::from).toList(),
                batch.getImportedAt());
    }
}
