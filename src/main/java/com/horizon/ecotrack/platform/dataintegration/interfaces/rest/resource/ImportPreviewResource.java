package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.application.ImportPreview;
import java.math.BigDecimal;
import java.util.List;

public record ImportPreviewResource(String fileName, int totalRows, int validCount, int invalidCount,
                                    List<ValidRowResource> validRows, List<RowIssueResource> issues) {

    public record ValidRowResource(int rowNumber, String emissionSourceId, String sourceName, String facilityName,
                                   String scope, String period, BigDecimal quantity, String unit) {}

    public static ImportPreviewResource from(ImportPreview preview) {
        var rows = preview.validRows().stream().map(r -> new ValidRowResource(r.rowNumber(), r.emissionSourceId(),
                r.sourceName(), r.facilityName(), r.scope(), r.period(), r.quantity(), r.unit())).toList();
        var issues = preview.issues().stream().map(RowIssueResource::from).toList();
        return new ImportPreviewResource(preview.fileName(), preview.totalRows(), rows.size(), issues.size(), rows, issues);
    }
}
