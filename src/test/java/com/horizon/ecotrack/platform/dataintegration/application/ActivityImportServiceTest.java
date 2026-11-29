package com.horizon.ecotrack.platform.dataintegration.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ActivityRow;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportStatus;
import com.horizon.ecotrack.platform.dataintegration.domain.model.IntegrationChannel;
import com.horizon.ecotrack.platform.dataintegration.domain.model.InvalidFileStructureException;
import com.horizon.ecotrack.platform.dataintegration.domain.model.RowIssue;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ActivityImportServiceTest {
    private static final String FILE = """
            emissionSourceId,period,quantity,unit
            src-boiler,2026-10,120,m3
            src-grid,2026-10,800,kWh
            src-other,2026-10,50,m3
            src-boiler,2026-10,130,m3
            src-grid,2026-1,10,kWh
            """;

    private InMemoryDataIntegration.Context context;

    @BeforeEach
    void setUp() { context = new InMemoryDataIntegration.Context(); }

    @Test
    void previewValidatesTheFileWithoutRegisteringAnything() {
        var preview = context.imports.preview(1L, "october.csv", FILE);

        assertThat(preview.totalRows()).isEqualTo(5);
        assertThat(preview.validRows()).extracting(ImportPreview.ValidRow::rowNumber).containsExactly(2, 3);
        assertThat(preview.validRows().get(1).sourceName()).isEqualTo("Grid electricity");
        assertThat(preview.issues()).extracting(RowIssue::getRowNumber).containsExactly(4, 5, 6);
        assertThat(preview.issues().get(0).getMessage()).contains("does not exist in the organization");
        assertThat(preview.issues().get(1).getMessage()).contains("row 2");
        assertThat(context.emissions.registered).isEmpty();
        assertThat(context.batches.findAll(1L)).isEmpty();
    }

    @Test
    void importRegistersOnlyValidRowsAndKeepsTheHistory() {
        var batch = context.imports.importCsv(1L, "october.csv", FILE);

        assertThat(batch.getStatus()).isEqualTo(ImportStatus.PARTIALLY_COMPLETED);
        assertThat(batch.getAcceptedRows()).isEqualTo(2);
        assertThat(batch.getRejectedRows()).isEqualTo(3);
        assertThat(context.emissions.registered).hasSize(2);
        assertThat(context.emissions.origins).containsOnly("CSV");
        assertThat(context.imports.history(1L)).hasSize(1);
        assertThat(context.imports.history(2L)).isEmpty();
    }

    @Test
    void fileWithoutTheRequiredStructureImportsNothing() {
        assertThatThrownBy(() -> context.imports.importCsv(1L, "bad.csv", "a,b,c\n1,2,3"))
                .isInstanceOf(InvalidFileStructureException.class);
        assertThatThrownBy(() -> context.imports.importCsv(1L, "data.xlsx", FILE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> context.imports.importCsv(9L, "data.csv", FILE))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThat(context.emissions.registered).isEmpty();
        assertThat(context.batches.findAll(1L)).isEmpty();
    }

    @Test
    void externalSystemRegistersRecordsOfTheOrganizationOfItsKey() {
        var issued = context.apiKeys.issue(1L, "ERP");
        var batch = context.imports.importFromExternalSystem(issued.apiKey(), List.of(
                new ActivityRow(1, "src-grid", "2026-11", new BigDecimal("900"), "kWh"),
                new ActivityRow(2, "src-other", "2026-11", BigDecimal.TEN, "m3"),
                new ActivityRow(3, "src-boiler", "2026-11", null, "m3")));

        assertThat(batch.getChannel()).isEqualTo(IntegrationChannel.API);
        assertThat(batch.getSourceName()).isEqualTo("ERP");
        assertThat(batch.getAcceptedRows()).isEqualTo(1);
        assertThat(batch.getIssues()).extracting(RowIssue::getRowNumber).containsExactly(2, 3);
        assertThat(context.emissions.origins).containsExactly("API");
        assertThat(context.imports.activityDataOf(issued.apiKey(), "2026-11")).hasSize(1);
        assertThatThrownBy(() -> context.imports.activityDataOf(issued.apiKey(), "11-2026"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> context.imports.importFromExternalSystem(issued.apiKey(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
