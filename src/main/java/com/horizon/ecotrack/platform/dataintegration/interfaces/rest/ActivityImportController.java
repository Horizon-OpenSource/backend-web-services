package com.horizon.ecotrack.platform.dataintegration.interfaces.rest;

import com.horizon.ecotrack.platform.dataintegration.application.ActivityImportService;
import com.horizon.ecotrack.platform.dataintegration.domain.model.CsvActivityFile;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ImportBatchResource;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource.ImportPreviewResource;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** CSV import of activity data (US-41). */
@org.springframework.security.access.prepost.PreAuthorize("denyAll()")
@RestController
@RequestMapping("/api/v1/activity-imports")
@Tag(name = "Activity imports", description = "Data Integration: preview and import of activity data from CSV files")
public class ActivityImportController {
    private final ActivityImportService service;
    public ActivityImportController(ActivityImportService service) { this.service = service; }

    @GetMapping(value = "/template", produces = "text/csv")
    @Operation(summary = "Download the CSV template with the required header")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.member()")
    public ResponseEntity<String> template() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"activity-data-template.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(CsvActivityFile.TEMPLATE);
    }

    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Validate a CSV file without importing it (US-41)",
            description = "Returns the valid rows and the rows with errors. Nothing is registered.")
    @ApiResponse(responseCode = "200", description = "File read")
    @ApiResponse(responseCode = "400", description = "The file is not a CSV file")
    @ApiResponse(responseCode = "404", description = "Organization not found")
    @ApiResponse(responseCode = "422", description = "The file does not have the required structure")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#organizationId)")
    public ImportPreviewResource preview(@RequestParam("organizationId") Long organizationId,
                                         @RequestParam("file") MultipartFile file) throws IOException {
        return ImportPreviewResource.from(service.preview(organizationId, file.getOriginalFilename(), content(file)));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import the valid rows of a CSV file (US-41)",
            description = "Valid rows are registered as activity data with origin CSV; invalid rows are rejected and reported.")
    @ApiResponse(responseCode = "201", description = "Import processed")
    @ApiResponse(responseCode = "400", description = "The file is not a CSV file")
    @ApiResponse(responseCode = "404", description = "Organization not found")
    @ApiResponse(responseCode = "422", description = "The file does not have the required structure; nothing was imported")
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN','ENVIRONMENTAL_ANALYST') and @tenantAccess.owns(#organizationId)")
    public ResponseEntity<ImportBatchResource> importFile(@RequestParam("organizationId") Long organizationId,
                                                          @RequestParam("file") MultipartFile file) throws IOException {
        var batch = service.importCsv(organizationId, file.getOriginalFilename(), content(file));
        return ResponseEntity.status(HttpStatus.CREATED).body(ImportBatchResource.from(batch));
    }

    @GetMapping
    @Operation(summary = "List the imports of an organization, the most recent first")
    @org.springframework.security.access.prepost.PreAuthorize("@tenantAccess.owns(#organizationId)")
    public List<ImportBatchResource> history(@RequestParam("organizationId") Long organizationId) {
        return service.history(organizationId).stream().map(ImportBatchResource::from).toList();
    }

    private static String content(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}
