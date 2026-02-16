package cz.pwc.slama.job.pwc.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RoutingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetRoute_Success() throws Exception {
        // When & Then
        mockMvc.perform(get("/routing/CZE/AUT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"));
    }

    @Test
    void testGetRoute_NoRouteFound() throws Exception {
        // When & Then - USA and AUS have no land connection
        mockMvc.perform(get("/routing/USA/AUS"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testGetRoute_SameCountry() throws Exception {
        // When & Then
        mockMvc.perform(get("/routing/DEU/DEU"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("DEU"))
                .andExpect(jsonPath("$.route.length()").value(1));
    }

    @Test
    void testGetRoute_LowercaseInput() throws Exception {
        // When & Then - lowercase input should be normalized to uppercase
        mockMvc.perform(get("/routing/cze/aut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"));
    }

    @Test
    void testGetRoute_MixedCaseInput() throws Exception {
        // When & Then - mixed case input should be normalized to uppercase
        mockMvc.perform(get("/routing/CzE/AuT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.route[0]").value("CZE"))
                .andExpect(jsonPath("$.route[1]").value("AUT"));
    }
}

