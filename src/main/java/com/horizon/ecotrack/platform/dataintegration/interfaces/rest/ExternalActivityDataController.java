package com.horizon.ecotrack.platform.dataintegration.interfaces.rest;

import com.horizon.ecotrack.platform.dataintegration.application.ActivityImportService;
import com.horizon.ecotrack.platform.dataintegration.application.ApiKeyService;
import com.horizon.ecotrack.platform.dataintegration.domain.model.ActivityRow;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ActivityDataRecordResource;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ExternalActivityDataResource;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ImportBatchResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** EcoTrack API for external business systems. Every request needs the X-API-Key header of the organization. */
@RestController
@RequestMapping("/api/v1/external/activity-data")
@Tag(name = "External activity data", description = "Data Integration: activity data sent or consulted by external systems with an API key")
public class ExternalActivityDataController {
    public static final String API_KEY_HEADER = "X-API-Key";

    private final ApiKeyService apiKeys;
    private final ActivityImportService imports;

    public ExternalActivityDataController(ApiKeyService apiKeys, ActivityImportService imports) {
        this.apiKeys = apiKeys;
        this.imports = imports;
    }

    @PostMapping
    @Operation(summary = "Send activity data of the organization of the API key",
            description = "Valid records are registered with origin API; invalid records are reported in the issues.")
    @ApiResponse(responseCode = "201", description = "Records processed")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or revoked API key")
    public ResponseEntity<ImportBatchResource> send(
            @Parameter(in = ParameterIn.HEADER, name = API_KEY_HEADER, required = true)
            @RequestHeader(value = API_KEY_HEADER, required = false) String apiKey,
            @Valid @RequestBody ExternalActivityDataResource request) {
        var key = apiKeys.authenticate(apiKey);
        var records = request.records();
        List<ActivityRow> rows = IntStream.range(0, records.size()).mapToObj(i -> {
            var r = records.get(i);
            return r == null ? new ActivityRow(i + 1, null, null, null, null)
                    : new ActivityRow(i + 1, r.emissionSourceId(), r.period(), r.quantity(), r.unit());
        }).toList();
        var batch = imports.importFromExternalSystem(key, rows);
        return ResponseEntity.status(HttpStatus.CREATED).body(ImportBatchResource.from(batch));
    }

    @GetMapping
    @Operation(summary = "Consult the activity data of the organization of the API key for one period (YYYY-MM)")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or revoked API key")
    public List<ActivityDataRecordResource> consult(
            @Parameter(in = ParameterIn.HEADER, name = API_KEY_HEADER, required = true)
            @RequestHeader(value = API_KEY_HEADER, required = false) String apiKey,
            @RequestParam("period") String period) {
        var key = apiKeys.authenticate(apiKey);
        return imports.activityDataOf(key, period).stream().map(ActivityDataRecordResource::from).toList();
    }
}
