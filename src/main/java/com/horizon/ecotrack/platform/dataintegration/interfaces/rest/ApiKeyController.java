package com.horizon.ecotrack.platform.dataintegration.interfaces.rest;

import com.horizon.ecotrack.platform.dataintegration.application.ApiKeyService;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ApiKeyResource;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.CreateApiKeyResource;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.IssuedApiKeyResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** API keys that external business systems use to send or consult activity data. */
@org.springframework.security.access.prepost.PreAuthorize("denyAll()")
@RestController
@RequestMapping("/api/v1/api-keys")
@Tag(name = "API keys", description = "Data Integration: API keys for external business systems")
public class ApiKeyController {
    private final ApiKeyService service;
    public ApiKeyController(ApiKeyService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "List the API keys of an organization (without their secret value)")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN') and @tenantAccess.owns(#organizationId)")
    public List<ApiKeyResource> list(@RequestParam("organizationId") Long organizationId) {
        return service.list(organizationId).stream().map(ApiKeyResource::from).toList();
    }

    @PostMapping
    @Operation(summary = "Issue an API key", description = "The response is the only time the key is shown; only its hash is stored.")
    @ApiResponse(responseCode = "201", description = "API key issued")
    @ApiResponse(responseCode = "404", description = "Organization not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN') and @tenantAccess.owns(#request.organizationId())")
    public ResponseEntity<IssuedApiKeyResource> issue(@Valid @RequestBody CreateApiKeyResource request) {
        var issued = service.issue(request.organizationId(), request.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(IssuedApiKeyResource.from(issued));
    }

    @DeleteMapping("/{apiKeyId}")
    @Operation(summary = "Revoke an API key", description = "The key stops working at once; it stays in the list as revoked.")
    @ApiResponse(responseCode = "204", description = "API key revoked")
    @ApiResponse(responseCode = "404", description = "API key not found")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN') and @tenantAccess.apiKey(#apiKeyId)")
    public ResponseEntity<Void> revoke(@PathVariable("apiKeyId") String apiKeyId) {
        service.revoke(apiKeyId);
        return ResponseEntity.noContent().build();
    }
}
