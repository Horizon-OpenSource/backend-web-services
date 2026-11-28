package com.horizon.ecotrack.platform.emissions.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.horizon.ecotrack.platform.emissions.application.ActivityDataService;
import com.horizon.ecotrack.platform.emissions.application.EmissionSourceService;
import com.horizon.ecotrack.platform.emissions.application.InMemoryEmissionsRepositories;
import com.horizon.ecotrack.platform.emissions.application.acl.ExternalOrganizationService;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.ActivityDataController;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.EmissionSourceController;
import com.horizon.ecotrack.platform.emissions.interfaces.rest.EmissionsExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class EmissionsControllerTest {
    private static final String BOILER = "{\"organizationId\":1,\"facilityId\":\"3\",\"facilityName\":\"Lima Plant\","
            + "\"name\":\"Natural gas boiler\",\"type\":\"Stationary combustion\",\"scope\":\"SCOPE_1\"}";

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var sources = new InMemoryEmissionsRepositories.Sources();
        var activities = new InMemoryEmissionsRepositories.Activities();
        var organizations = new ExternalOrganizationService(id -> id != null && id == 1L);
        mvc = MockMvcBuilders.standaloneSetup(
                        new EmissionSourceController(new EmissionSourceService(sources, activities, organizations)),
                        new ActivityDataController(new ActivityDataService(activities, sources)))
                .setControllerAdvice(new EmissionsExceptionHandler()).build();
    }

    private String idOf(String json) {
        return json.replaceAll("^\\{\"id\":\"([^\"]+)\".*$", "$1");
    }

    private String createBoiler() throws Exception {
        return idOf(mvc.perform(post("/api/v1/emission-sources").contentType(MediaType.APPLICATION_JSON).content(BOILER))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.organizationId").value(1))
                .andReturn().getResponse().getContentAsString());
    }

    @Test
    void sourceCrudAndValidation() throws Exception {
        String id = createBoiler();
        mvc.perform(get("/api/v1/emission-sources").param("organizationId", "1").param("scope", "SCOPE_1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/v1/emission-sources").param("organizationId", "1").param("scope", "SCOPE_2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(put("/api/v1/emission-sources/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(BOILER.replace("Natural gas boiler", "LPG boiler")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("LPG boiler"));
        mvc.perform(post("/api/v1/emission-sources").contentType(MediaType.APPLICATION_JSON)
                        .content(BOILER.replace("SCOPE_1", "SCOPE_9")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/emission-sources").contentType(MediaType.APPLICATION_JSON)
                        .content(BOILER.replace("\"organizationId\":1", "\"organizationId\":7")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/emission-sources/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/emission-sources/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void activityDataIncludesSourceScopeAndFiltersByPeriod() throws Exception {
        String sourceId = createBoiler();
        String activity = "{\"emissionSourceId\":\"" + sourceId + "\",\"period\":\"2026-10\",\"quantity\":120.5,"
                + "\"unit\":\"m3\",\"origin\":\"MANUAL\"}";
        String activityId = idOf(mvc.perform(post("/api/v1/activity-data").contentType(MediaType.APPLICATION_JSON).content(activity))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.scope").value("SCOPE_1"))
                .andExpect(jsonPath("$.sourceName").value("Natural gas boiler"))
                .andReturn().getResponse().getContentAsString());

        mvc.perform(get("/api/v1/activity-data").param("organizationId", "1").param("period", "2026-10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/v1/activity-data").param("organizationId", "1").param("period", "2026-09"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/v1/activity-data").param("period", "2026-13")).andExpect(status().isBadRequest());

        mvc.perform(delete("/api/v1/emission-sources/" + sourceId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/v1/activity-data/" + activityId)).andExpect(status().isNoContent());
        mvc.perform(delete("/api/v1/emission-sources/" + sourceId)).andExpect(status().isNoContent());
    }
}
