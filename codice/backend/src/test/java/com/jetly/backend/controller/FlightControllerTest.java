package com.jetly.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jetly.backend.dto.FlightBookingDto;
import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.interfaces.CustomerService;
import com.jetly.backend.interfaces.FlightService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FlightController.class)
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlightService flightService;

    @MockitoBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetAllAirports_Success() throws Exception {
        when(flightService.getAvailableAirports(null)).thenReturn(List.of());

        mockMvc.perform(get("/api/flights/airports/all"))
                .andExpect(status().isOk());

        verify(flightService).getAvailableAirports(null);
    }

    @Test
    void testBookFlight_Success() throws Exception {
        FlightBookingDto bookingDto = new FlightBookingDto(
                "JET123", "FCO", "LIN", LocalDateTime.now().plusDays(1), 4, 500.0, "user"
        );

        mockMvc.perform(post("/api/flights/book")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bookingDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(customerService).bookFlight(eq("JET123"), eq("FCO"), eq("LIN"), any(), eq(4), eq("user"));
    }

    @Test
    void testDeleteFlight_Success() throws Exception {
        mockMvc.perform(delete("/api/flights/FL123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(customerService).cancelFlight("FL123");
    }

    @Test
    void testGetCities_Success() throws Exception {
        when(flightService.getAvailableCities()).thenReturn(List.of("Roma", "Milano"));
        mockMvc.perform(get("/api/flights/cities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Roma"))
                .andExpect(jsonPath("$[1]").value("Milano"));
    }

    @Test
    void testUpdateFlight_Success() throws Exception {
        FlightDto dto = new FlightDto(
                "FL1", "FCO", "LIN", LocalDateTime.now().plusDays(1), 1.5, 500.0, 4, "J1"
        );
        mockMvc.perform(put("/api/flights/FL1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
                
        verify(customerService).editFlight(eq("FL1"), any());
    }
}
