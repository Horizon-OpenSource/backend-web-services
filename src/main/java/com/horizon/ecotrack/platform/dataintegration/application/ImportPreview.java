package com.horizon.ecotrack.platform.dataintegration.application;

import com.horizon.ecotrack.platform.dataintegration.domain.model.RowIssue;
import java.math.BigDecimal;
import java.util.List;

/** What would be imported from a file, before importing it (US-41). Nothing is saved. */
public record ImportPreview(String fileName, int totalRows, List<ValidRow> validRows, List<RowIssue> issues) {

    /** A row that can be imported, with the emission source it belongs to. */
    public record ValidRow(int rowNumber, String emissionSourceId, String sourceName, String facilityName, String scope,
                           String period, BigDecimal quantity, String unit) {}
}
