package com.horizon.ecotrack.platform.carbonfootprint.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.horizon.ecotrack.platform.carbonfootprint.application.InMemoryRepositories;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.CarbonFootprintExceptionHandler;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.EmissionFactorController;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.FactorAssignmentController;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.rest.FootprintCalculationController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class CarbonFootprintControllerTest {
    private static final String CALCULATE_OCTOBER = "{\"organizationId\":1,\"period\":\"2026-10\"}";

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var context = new InMemoryRepositories.Context();
        context.emissions.add("a1", 1L, "Boiler", "SCOPE_1", "2026-10", "100", "m3");
        mvc = MockMvcBuilders.standaloneSetup(new EmissionFactorController(context.factorService),
                        new FactorAssignmentController(context.assignmentService),
                        new FootprintCalculationController(context.calculationService))
                .setControllerAdvice(new CarbonFootprintExceptionHandler()).build();
    }

    private String createGasFactor() throws Exception {
        String body = mvc.perform(post("/api/v1/emission-factors").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Natural gas\",\"scope\":\"SCOPE_1\",\"unit\":\"m3\",\"value\":2.0,\"source\":\"Test\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return body.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
    }

    private void assign(String activityDataId, String factorId) throws Exception {
        mvc.perform(put("/api/v1/factor-assignments/" + activityDataId).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":1,\"emissionFactorId\":\"" + factorId + "\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.emissionFactorId").value(factorId));
    }

    @Test
    void factorCrudAndValidation() throws Exception {
        String id = createGasFactor();
        mvc.perform(get("/api/v1/emission-factors/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.unit").value("m3"));
        mvc.perform(get("/api/v1/emission-factors").param("scope", "SCOPE_2")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(post("/api/v1/emission-factors").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"scope\":\"SCOPE_9\",\"unit\":\"m3\",\"value\":-1,\"source\":\"x\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/v1/emission-factors/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/emission-factors/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void calculationWithoutFactorsListsThePendingRecords() throws Exception {
        mvc.perform(post("/api/v1/footprint-calculations").contentType(MediaType.APPLICATION_JSON).content(CALCULATE_OCTOBER))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.pending[0].reason").value("MISSING_FACTOR"))
                .andExpect(jsonPath("$.pending[0].activityDataId").value("a1"));
    }

    @Test
    void assignCalculateThenReadResultsAndHistory() throws Exception {
        String factorId = createGasFactor();
        assign("a1", factorId);
        mvc.perform(get("/api/v1/factor-assignments").param("organizationId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));

        mvc.perform(post("/api/v1/footprint-calculations").contentType(MediaType.APPLICATION_JSON).content(CALCULATE_OCTOBER))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.total").value(200.0))
                .andExpect(jsonPath("$.items[0].activityDataId").value("a1"));

        mvc.perform(get("/api/v1/footprint-calculations/results").param("organizationId", "1").param("period", "2026-10"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.scopes.length()").value(3))
                .andExpect(jsonPath("$.scopes[0].records").value(1));
        mvc.perform(get("/api/v1/footprint-calculations/latest").param("organizationId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/v1/footprint-calculations/history").param("organizationId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/v1/footprint-calculations/results").param("organizationId", "1").param("period", "2026-01"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/footprint-calculations/results").param("organizationId", "1"))
                .andExpect(status().isBadRequest());

        mvc.perform(delete("/api/v1/emission-factors/" + factorId)).andExpect(status().isConflict());
        mvc.perform(delete("/api/v1/factor-assignments/a1").param("organizationId", "1")).andExpect(status().isNoContent());
    }

    @Test
    void incompatibleFactorAndInvalidRequestsAreRejected() throws Exception {
        String body = mvc.perform(post("/api/v1/emission-factors").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Grid\",\"scope\":\"SCOPE_2\",\"unit\":\"kWh\",\"value\":0.5,\"source\":\"Test\"}"))
                .andReturn().getResponse().getContentAsString();
        String gridId = body.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
        mvc.perform(put("/api/v1/factor-assignments/a1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":1,\"emissionFactorId\":\"" + gridId + "\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/footprint-calculations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"organizationId\":1,\"period\":\"2026-99\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/footprint-calculations").contentType(MediaType.APPLICATION_JSON).content("not json"))
                .andExpect(status().isBadRequest());
    }
}
