package com.jetly.backend.service;

import com.jetly.backend.dto.AirportDto;
import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Citta;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.CittaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FlightServiceTest {

    @Mock
    private AeroportoRepository aeroportoRepository;
    @Mock
    private CittaRepository cittaRepository;

    @InjectMocks
    private FlightServiceImpl flightService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAvailableCities() {
        Citta c1 = new Citta();
        c1.setNome("Roma");
        when(cittaRepository.findAll()).thenReturn(List.of(c1));

        List<String> cities = flightService.getAvailableCities();

        assertEquals(1, cities.size());
        assertEquals("Roma", cities.get(0));
    }

    @Test
    void testGetAvailableAirports_All() {
        Aeroporto a = new Aeroporto();
        a.setCodiceIATA("FCO");
        a.setNome("Fiumicino");
        Citta c = new Citta();
        c.setNome("Roma");
        a.setCitta(c);
        
        when(aeroportoRepository.findAll()).thenReturn(List.of(a));

        List<AirportDto> airports = flightService.getAvailableAirports(null);

        assertEquals(1, airports.size());
        assertEquals("FCO", airports.get(0).codiceIATA());
    }

    @Test
    void testGetAvailableAirports_ByCity() {
        Aeroporto a = new Aeroporto();
        a.setCodiceIATA("LIN");
        a.setNome("Linate");
        Citta c = new Citta();
        c.setNome("Milano");
        a.setCitta(c);

        when(aeroportoRepository.findByCittaNomeIgnoreCase("Milano")).thenReturn(List.of(a));

        List<AirportDto> airports = flightService.getAvailableAirports("Milano");

        assertEquals(1, airports.size());
        assertEquals("LIN", airports.get(0).codiceIATA());
    }

    @Test
    void testGetAirportAvailability_Exists() {
        when(aeroportoRepository.existsById("FCO")).thenReturn(true);
        boolean available = flightService.getAirportAvailability("FCO", null);
        assertTrue(available);
    }

    @Test
    void testGetAirportAvailability_NotExists() {
        when(aeroportoRepository.existsById("UNKNOWN")).thenReturn(false);
        boolean available = flightService.getAirportAvailability("UNKNOWN", null);
        assertFalse(available);
    }
}
