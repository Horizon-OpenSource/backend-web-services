package com.horizon.ecotrack.platform.dataintegration.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ApiKey;
import com.horizon.ecotrack.platform.dataintegration.domain.model.CsvActivityFile;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportBatch;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ImportStatus;
import com.horizon.ecotrack.platform.dataintegration.domain.model.IntegrationChannel;
import com.horizon.ecotrack.platform.dataintegration.domain.model.InvalidFileStructureException;
import com.horizon.ecotrack.platform.dataintegration.domain.model.RowIssue;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class DataIntegrationDomainTest {
    private static final Instant NOW = Instant.parse("2026-11-28T12:00:00Z");
    private static final String HASH = "a".repeat(64);

    @Test
    void readsValidRowsAndReportsInvalidRowsWithTheirLine() {
        var parsed = CsvActivityFile.parse("""
                emissionSourceId,period,quantity,unit
                src-boiler,2026-10,120.5,m3

                src-grid,2026-13,10,kWh
                src-grid,2026-10,abc,kWh
                src-grid,2026-10,-4,kWh
                src-grid,2026-10,5
                "src-grid",2026-11,"1500",kWh
                """);

        assertThat(parsed.rows()).extracting(r -> r.rowNumber()).containsExactly(2, 8);
        assertThat(parsed.rows().get(0).quantity()).isEqualByComparingTo("120.5");
        assertThat(parsed.rows().get(1).emissionSourceId()).isEqualTo("src-grid");
        assertThat(parsed.issues()).extracting(RowIssue::getRowNumber).containsExactly(4, 5, 6, 7);
        assertThat(parsed.issues().get(0).getMessage()).contains("period");
        assertThat(parsed.issues().get(3).getMessage()).contains("4 columns");
        assertThat(parsed.totalRows()).isEqualTo(6);
    }

    @Test
    void acceptsSemicolonWithDecimalCommaAndByteOrderMark() {
        var parsed = CsvActivityFile.parse("\uFEFFEmissionSourceId;Period;Quantity;Unit\r\nsrc-boiler;2026-10;12,75;m3\r\n");
        assertThat(parsed.rows()).hasSize(1);
        assertThat(parsed.rows().get(0).quantity()).isEqualByComparingTo(new BigDecimal("12.75"));
    }

    @Test
    void rejectsFilesWithoutTheRequiredStructure() {
        assertThatThrownBy(() -> CsvActivityFile.parse("")).isInstanceOf(InvalidFileStructureException.class);
        assertThatThrownBy(() -> CsvActivityFile.parse("source,period,amount\nx,2026-10,1"))
                .isInstanceOf(InvalidFileStructureException.class).hasMessageContaining("header");
        assertThatThrownBy(() -> CsvActivityFile.parse("emissionSourceId,period,quantity,unit\n\n"))
                .isInstanceOf(InvalidFileStructureException.class).hasMessageContaining("no data rows");
    }

    @Test
    void importStatusDependsOnAcceptedAndRejectedRows() {
        var issue = List.of(new RowIssue(3, "invalid"));
        assertThat(new ImportBatch(1L, IntegrationChannel.CSV, "a.csv", 2, List.of(), NOW).getStatus())
                .isEqualTo(ImportStatus.COMPLETED);
        var partial = new ImportBatch(1L, IntegrationChannel.CSV, "a.csv", 2, issue, NOW);
        assertThat(partial.getStatus()).isEqualTo(ImportStatus.PARTIALLY_COMPLETED);
        assertThat(partial.getTotalRows()).isEqualTo(3);
        assertThat(partial.getRejectedRows()).isEqualTo(1);
        assertThat(new ImportBatch(1L, IntegrationChannel.API, "ERP", 0, issue, NOW).getStatus())
                .isEqualTo(ImportStatus.REJECTED);
        assertThatThrownBy(() -> new ImportBatch(1L, IntegrationChannel.CSV, "a.csv", 0, List.of(), NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void revokedApiKeyCannotBeUsed() {
        var key = new ApiKey(1L, "ERP", "eco_abcdefgh", HASH, NOW);
        key.markUsed(NOW);
        assertThat(key.getLastUsedAt()).isEqualTo(NOW);
        key.revoke(NOW);
        assertThat(key.isActive()).isFalse();
        assertThatThrownBy(() -> key.markUsed(NOW)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new ApiKey(1L, "ERP", "eco_abcdefgh", "plain-key", NOW))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
