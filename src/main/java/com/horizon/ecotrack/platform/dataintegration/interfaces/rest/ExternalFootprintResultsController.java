package com.horizon.ecotrack.platform.dataintegration.interfaces.rest;

import com.horizon.ecotrack.platform.dataintegration.application.ApiKeyService;
import com.horizon.ecotrack.platform.dataintegration.application.FootprintResultsQueryService;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.FootprintResultResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** EcoTrack API: official carbon footprint results for external business systems (TS-03). */
@RestController
@RequestMapping("/api/v1/external/footprint-results")
@Tag(name = "External footprint results", description = "Data Integration: carbon footprint results consulted by external systems with an API key")
public class ExternalFootprintResultsController {
    private final ApiKeyService apiKeys;
    private final FootprintResultsQueryService results;

    public ExternalFootprintResultsController(ApiKeyService apiKeys, FootprintResultsQueryService results) {
        this.apiKeys = apiKeys;
        this.results = results;
    }

    @GetMapping
    @Operation(summary = "Consult the carbon footprint results of the organization of the API key (TS-03)",
            description = "Latest result of every calculated period, most recent first. Values in kgCO2e.")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or revoked API key")
    public List<FootprintResultResource> list(
            @Parameter(in = ParameterIn.HEADER, name = ExternalActivityDataController.API_KEY_HEADER, required = true)
            @RequestHeader(value = ExternalActivityDataController.API_KEY_HEADER, required = false) String apiKey) {
        var key = apiKeys.authenticate(apiKey);
        return results.resultsOf(key).stream().map(FootprintResultResource::from).toList();
    }

    @GetMapping("/{period}")
    @Operation(summary = "Consult the carbon footprint result of one period (YYYY-MM) (TS-03)")
    @ApiResponse(responseCode = "401", description = "Missing, invalid or revoked API key")
    @ApiResponse(responseCode = "404", description = "There are no results for the period")
    public FootprintResultResource get(
            @Parameter(in = ParameterIn.HEADER, name = ExternalActivityDataController.API_KEY_HEADER, required = true)
            @RequestHeader(value = ExternalActivityDataController.API_KEY_HEADER, required = false) String apiKey,
            @PathVariable("period") String period) {
        var key = apiKeys.authenticate(apiKey);
        return FootprintResultResource.from(results.resultOf(key, period));
    }
}
