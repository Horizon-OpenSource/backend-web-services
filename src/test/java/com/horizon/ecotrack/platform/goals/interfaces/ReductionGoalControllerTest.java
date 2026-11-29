package com.horizon.ecotrack.platform.goals.interfaces;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.horizon.ecotrack.platform.goals.application.InMemoryGoals;
import com.horizon.ecotrack.platform.goals.interfaces.rest.GoalsExceptionHandler;
import com.horizon.ecotrack.platform.goals.interfaces.rest.ReductionGoalController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ReductionGoalControllerTest {
    private static final String GOAL = "{\"organizationId\":1,\"name\":\"Reduce 20%\",\"indicator\":\"TOTAL_EMISSIONS\","
            + "\"baselineValue\":1000,\"targetValue\":800,\"targetDate\":\"2027-12-31\"}";

    private MockMvc mvc;
    private InMemoryGoals.Context context;

    @BeforeEach
    void setUp() {
        context = new InMemoryGoals.Context();
        mvc = MockMvcBuilders.standaloneSetup(new ReductionGoalController(context.service))
                .setControllerAdvice(new GoalsExceptionHandler()).build();
    }

    private String createGoal() throws Exception {
        String body = mvc.perform(post("/api/v1/reduction-goals").contentType(MediaType.APPLICATION_JSON).content(GOAL))
                .andExpect(status().isCreated()).andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.unit").value("kgCO2e"))
                .andReturn().getResponse().getContentAsString();
        return body.replaceAll("^\\{\"id\":\"([^\"]+)\".*$", "$1");
    }

    @Test
    void goalCrudStatusAndValidation() throws Exception {
        String id = createGoal();
        mvc.perform(get("/api/v1/reduction-goals").param("organizationId", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].progress").doesNotExist());
        mvc.perform(put("/api/v1/reduction-goals/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Reduce 30%\",\"indicator\":\"SCOPE_2\",\"baselineValue\":1000,"
                                + "\"targetValue\":700,\"targetDate\":\"2027-12-31\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.indicator").value("SCOPE_2"));
        mvc.perform(patch("/api/v1/reduction-goals/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"AT_RISK\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("AT_RISK"));
        mvc.perform(patch("/api/v1/reduction-goals/" + id + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/reduction-goals").contentType(MediaType.APPLICATION_JSON)
                        .content(GOAL.replace("\"targetValue\":800", "\"targetValue\":1500")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/reduction-goals").contentType(MediaType.APPLICATION_JSON)
                        .content(GOAL.replace("\"organizationId\":1", "\"organizationId\":9")))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/reduction-goals/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/reduction-goals/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void plansInitiativesAndProgress() throws Exception {
        String id = createGoal();
        context.carbonFootprint.add(1L, "2026-10", "900", "300", "450", "150");

        String body = mvc.perform(post("/api/v1/reduction-goals/" + id + "/plans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Energy plan\",\"description\":\"LED\",\"responsible\":\"Operations\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progress.percentage").value(50.0))
                .andExpect(jsonPath("$.plans[0].name").value("Energy plan"))
                .andReturn().getResponse().getContentAsString();
        String planId = body.replaceAll(".*\"plans\":\\[\\{\"id\":\"([^\"]+)\".*", "$1");

        body = mvc.perform(post("/api/v1/reduction-goals/" + id + "/plans/" + planId + "/initiatives")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"LED lighting\",\"expectedReduction\":80}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plans[0].initiatives[0].status").value("PLANNED"))
                .andReturn().getResponse().getContentAsString();
        String initiativeId = body.replaceAll(".*\"initiatives\":\\[\\{\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(patch("/api/v1/reduction-goals/" + id + "/plans/" + planId + "/initiatives/" + initiativeId + "/status")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.plans[0].completionPercentage").value(100.0));
        mvc.perform(delete("/api/v1/reduction-goals/" + id + "/plans/" + planId + "/initiatives/" + initiativeId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.plans[0].initiatives.length()").value(0));
        mvc.perform(delete("/api/v1/reduction-goals/" + id + "/plans/missing")).andExpect(status().isNotFound());
        mvc.perform(delete("/api/v1/reduction-goals/" + id + "/plans/" + planId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.plans.length()").value(0));
    }
}
