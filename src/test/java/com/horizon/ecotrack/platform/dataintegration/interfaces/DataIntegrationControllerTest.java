package com.horizon.ecotrack.platform.dataintegration.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.horizon.ecotrack.platform.dataintegration.application.InMemoryDataIntegration;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.ActivityImportController;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.ApiKeyController;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.DataIntegrationExceptionHandler;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.ExternalActivityDataController;
import com.horizon.ecotrack.platform.dataintegration.interfaces.rest.ExternalFootprintResultsController;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class DataIntegrationControllerTest {
    private static final String CSV = "emissionSourceId,period,quantity,unit\n"
            + "src-boiler,2026-10,120,m3\n"
            + "src-other,2026-10,50,m3\n";

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var context = new InMemoryDataIntegration.Context();
        mvc = MockMvcBuilders.standaloneSetup(new ActivityImportController(context.imports),
                        new ApiKeyController(context.apiKeys),
                        new ExternalActivityDataController(context.apiKeys, context.imports),
                        new ExternalFootprintResultsController(context.apiKeys, context.footprintResults))
                .setControllerAdvice(new DataIntegrationExceptionHandler()).build();
    }

    private static MockMultipartFile file(String name, String content) {
        return new MockMultipartFile("file", name, "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void previewAndImportACsvFile() throws Exception {
        mvc.perform(get("/api/v1/activity-imports/template"))
                .andExpect(status().isOk()).andExpect(content().string("emissionSourceId,period,quantity,unit\n"));

        mvc.perform(multipart("/api/v1/activity-imports/preview").file(file("october.csv", CSV)).param("organizationId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validCount").value(1))
                .andExpect(jsonPath("$.invalidCount").value(1))
                .andExpect(jsonPath("$.issues[0].rowNumber").value(3));
        mvc.perform(get("/api/v1/activity-imports").param("organizationId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

        mvc.perform(multipart("/api/v1/activity-imports").file(file("october.csv", CSV)).param("organizationId", "1"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PARTIALLY_COMPLETED"))
                .andExpect(jsonPath("$.channel").value("CSV"))
                .andExpect(jsonPath("$.acceptedRows").value(1));
        mvc.perform(get("/api/v1/activity-imports").param("organizationId", "1"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].sourceName").value("october.csv"));
    }

    @Test
    void rejectsFilesThatCannotBeImported() throws Exception {
        mvc.perform(multipart("/api/v1/activity-imports").file(file("bad.csv", "a,b\n1,2")).param("organizationId", "1"))
                .andExpect(status().is(422));
        mvc.perform(multipart("/api/v1/activity-imports").file(file("data.txt", CSV)).param("organizationId", "1"))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/api/v1/activity-imports").file(file("data.csv", CSV)).param("organizationId", "9"))
                .andExpect(status().isNotFound());
        mvc.perform(multipart("/api/v1/activity-imports").param("organizationId", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void externalSystemUsesAnApiKeyUntilItIsRevoked() throws Exception {
        String body = mvc.perform(post("/api/v1/api-keys").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":1,\"name\":\"ERP\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.apiKey.active").value(true))
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll("^.*\"apiKey\":\\{\"id\":\"([^\"]+)\".*$", "$1");
        String key = body.replaceAll("^.*\"key\":\"([^\"]+)\".*$", "$1");

        mvc.perform(get("/api/v1/api-keys").param("organizationId", "1"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].key").doesNotExist());

        String records = "{\"records\":[{\"emissionSourceId\":\"src-grid\",\"period\":\"2026-11\",\"quantity\":900,\"unit\":\"kWh\"},"
                + "{\"emissionSourceId\":\"src-grid\",\"period\":\"2026-11\",\"quantity\":0,\"unit\":\"kWh\"}]}";
        mvc.perform(post("/api/v1/external/activity-data").contentType(MediaType.APPLICATION_JSON).content(records))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/v1/external/activity-data").header("X-API-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(records))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.channel").value("API"))
                .andExpect(jsonPath("$.acceptedRows").value(1))
                .andExpect(jsonPath("$.issues[0].rowNumber").value(2));
        mvc.perform(get("/api/v1/external/activity-data").header("X-API-Key", key).param("period", "2026-11"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].sourceName").value("Grid electricity"));

        mvc.perform(delete("/api/v1/api-keys/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/external/activity-data").header("X-API-Key", key).param("period", "2026-11"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void externalSystemConsultsTheFootprintResultsOfItsOrganization() throws Exception {
        String body = mvc.perform(post("/api/v1/api-keys").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":1,\"name\":\"BI tool\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String key = body.replaceAll("^.*\"key\":\"([^\"]+)\".*$", "$1");

        mvc.perform(get("/api/v1/external/footprint-results")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/v1/external/footprint-results").header("X-API-Key", key))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].period").value("2026-10"))
                .andExpect(jsonPath("$[0].unit").value("kgCO2e"));
        mvc.perform(get("/api/v1/external/footprint-results/2026-09").header("X-API-Key", key))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalEmissions").value(1500));
        mvc.perform(get("/api/v1/external/footprint-results/2026-01").header("X-API-Key", key))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/external/footprint-results/2026-1").header("X-API-Key", key))
                .andExpect(status().isBadRequest());
    }
}
