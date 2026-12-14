package com.stagecraft.intelligence;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {"app.seed.enabled=true"})
class PlatformIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    private String login(String email, String password) throws Exception {
        String body = mapper.writeValueAsString(Map.of("email", email, "password", password));
        MvcResult result = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private JsonNode getJson(String path, String token) throws Exception {
        MvcResult result = mvc.perform(get(path).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return mapper.readTree(result.getResponse().getContentAsString());
    }

    @Test
    void seededWorkspaceIsVisibleWithinTenant() throws Exception {
        String token = login("admin@stagecraft.io", "Admin#2026");

        JsonNode venues = getJson("/api/venues", token);
        assertThat(venues.size()).isEqualTo(2);

        JsonNode productions = getJson("/api/productions", token);
        assertThat(productions.size()).isEqualTo(4);

        JsonNode kpis = getJson("/api/dashboard", token).get("kpis");
        assertThat(kpis.get("venues").asInt()).isEqualTo(2);
        assertThat(kpis.get("productionsTotal").asInt()).isEqualTo(4);
        assertThat(kpis.get("equipmentTotal").asInt()).isEqualTo(24);
        assertThat(kpis.get("openIncidents").asInt()).isEqualTo(2);
    }

    @Test
    void rivalTenantCannotSeePrimaryTenantData() throws Exception {
        String token = login("rival@aurora.io", "Rival#2026");

        JsonNode venues = getJson("/api/venues", token);
        assertThat(venues.size()).isEqualTo(1);
        assertThat(venues.get(0).get("name").asText()).isEqualTo("Aurora Dome");

        JsonNode productions = getJson("/api/productions", token);
        assertThat(productions.size()).isZero();
    }

    @Test
    void aiForecastReturns503WhenServiceOffline() throws Exception {
        String token = login("producer@stagecraft.io", "Producer#2026");
        JsonNode productions = getJson("/api/productions", token);
        String productionId = productions.get(0).get("id").asText();

        mvc.perform(post("/api/ai/forecast/" + productionId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mvc.perform(get("/api/venues"))
                .andExpect(status().isUnauthorized());
    }
}
