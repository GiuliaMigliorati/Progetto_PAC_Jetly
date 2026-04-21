package com.jetly.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jetly.backend.dto.JetDto;
import com.jetly.backend.dto.OwnerDashboardDto;
import com.jetly.backend.interfaces.OwnerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OwnerController.class)
class OwnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OwnerService ownerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetStats() throws Exception {
        OwnerDashboardDto dto = new OwnerDashboardDto(1000.0, 5, 20.0, 3, List.of(), List.of());
        when(ownerService.getDashboardStats("owner1")).thenReturn(dto);

        mockMvc.perform(get("/api/owner/stats")
                .param("username", "owner1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.monthlyEarnings").value(1000.0))
                .andExpect(jsonPath("$.completedFlights").value(5));
        
        verify(ownerService).getDashboardStats("owner1");
    }

    @Test
    void testAddJet() throws Exception {
        JetDto dto = new JetDto("J1", "Cessna", 4, "FCO", "owner1", "AVAILABLE");

        mockMvc.perform(post("/api/owner/jet")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(ownerService).addJet(any(JetDto.class));
    }

    @Test
    void testRemoveJet() throws Exception {
        mockMvc.perform(delete("/api/owner/jet/J1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(ownerService).removeJet("J1");
    }

    @Test
    void testToggleStandBy() throws Exception {
        mockMvc.perform(post("/api/owner/jet/J1/toggle-standby"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(ownerService).toggleStandBy("J1");
    }

    @Test
    void testGetModels() throws Exception {
        when(ownerService.getJetModels()).thenReturn(List.of("Cessna", "Boeing"));

        mockMvc.perform(get("/api/owner/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Cessna"));
    }
}
