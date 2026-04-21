package com.jetly.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jetly.backend.dto.BookingRequestDto;
import com.jetly.backend.dto.OptimizationDto;
import com.jetly.backend.interfaces.UtilityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UtilityController.class)
class UtilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UtilityService utilityService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testOptimize() throws Exception {
        BookingRequestDto request = new BookingRequestDto(null, "FCO", "LIN", LocalDateTime.now().plusDays(1), 4, "testuser");
        OptimizationDto result = new OptimizationDto("J1", "Gulfstream G650", 1000.0, 4, 200.0, 800.0, 1.5, 100.0);
        
        when(utilityService.optimize(anyString(), anyString(), any(), anyInt())).thenReturn(result);

        mockMvc.perform(post("/api/utility/optimize")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jetId").value("J1"))
                .andExpect(jsonPath("$.modelName").value("Gulfstream G650"));
        
        verify(utilityService).optimize(anyString(), anyString(), any(), anyInt());
    }

    @Test
    void testSearch() throws Exception {
        BookingRequestDto request = new BookingRequestDto(null, "FCO", "LIN", LocalDateTime.now().plusDays(1), 4, "testuser");
        List<OptimizationDto> results = List.of(new OptimizationDto("J1", "Gulfstream G650", 1000.0, 4, 200.0, 800.0, 1.5, 100.0));
        
        when(utilityService.search(anyString(), anyString(), any(), anyInt())).thenReturn(results);

        mockMvc.perform(post("/api/utility/search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jetId").value("J1"))
                .andExpect(jsonPath("$[0].modelName").value("Gulfstream G650"));
        
        verify(utilityService).search(anyString(), anyString(), any(), anyInt());
    }

    @Test
    void testGetDistance_Success() throws Exception {
        when(utilityService.getAirportDistance("FCO", "LIN")).thenReturn(500.0);

        mockMvc.perform(get("/api/utility/distance")
                .param("from", "FCO")
                .param("to", "LIN"))
                .andExpect(status().isOk())
                .andExpect(content().string("500.0"));
        
        verify(utilityService).getAirportDistance("FCO", "LIN");
    }

    @Test
    void testGetDistance_MissingParams() throws Exception {
        mockMvc.perform(get("/api/utility/distance"))
                .andExpect(status().isBadRequest());
    }
}
