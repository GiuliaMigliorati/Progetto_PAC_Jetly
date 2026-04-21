package com.jetly.backend.service;

import com.jetly.backend.dto.OptimizationDto;
import com.jetly.backend.model.*;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.JetRepository;
import com.jetly.backend.repository.VoloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class UtilityServiceTest {

    @Mock
    private AeroportoRepository aeroportoRepository;
    @Mock
    private JetRepository jetRepository;
    @Mock
    private VoloRepository voloRepository;

    @InjectMocks
    private UtilityServiceImpl utilityService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAirportDistance_Success() {
        Aeroporto a1 = new Aeroporto();
        a1.setCodiceIATA("FCO");
        a1.setNome("Fiumicino");
        a1.setLatitudine(41.8);
        a1.setLongitudine(12.2);

        Aeroporto a2 = new Aeroporto();
        a2.setCodiceIATA("LIN");
        a2.setNome("Linate");
        a2.setLatitudine(45.4);
        a2.setLongitudine(9.2);
        
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(a1));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(a2));
        
        double dist = utilityService.getAirportDistance("FCO", "LIN");
        assertTrue(dist > 400 && dist < 500);
    }

    @Test
    void testGetJetAvailability_ConflictWithVolo() {
        Jet jet = new Jet();
        jet.setId("J1");
        Volo v = new Volo();
        v.setData(LocalDateTime.now().plusHours(1));
        
        when(jetRepository.findById("J1")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJetAndDataBetween(any(), any(), any())).thenReturn(List.of(v));

        boolean available = utilityService.getJetAvailability("J1", LocalDateTime.now());
        assertFalse(available);
    }

    @Test
    void testOptimize_ReturnsBestOption() {
        Aeroporto a1 = new Aeroporto();
        a1.setCodiceIATA("FCO");
        a1.setLatitudine(41.8);
        a1.setLongitudine(12.2);

        Aeroporto a2 = new Aeroporto();
        a2.setCodiceIATA("LIN");
        a2.setLatitudine(45.4);
        a2.setLongitudine(9.2);
        
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(a1));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(a2));

        Jet jet = new Jet();
        jet.setId("J1");
        ModelloJet mod = new ModelloJet();
        mod.setNome("Test");
        mod.setAutonomia(5000.0);
        mod.setNumPasseggeri(10);
        mod.setValore(10000000.0);
        mod.setConsumo(100.0);
        mod.setVelocita(800.0);
        jet.setModello(mod);
        jet.setPagaPilota(30000.0);

        when(jetRepository.findAll()).thenReturn(List.of(jet));
        when(jetRepository.findById("J1")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJetAndDataBetween(any(), any(), any())).thenReturn(List.of());

        OptimizationDto result = utilityService.optimize("FCO", "LIN", LocalDateTime.now(), 4);
        assertNotNull(result);
        assertEquals("J1", result.jetId());
    }

    @Test
    void testGetAirportDistance_AirportNotFound() {
        when(aeroportoRepository.findById("UNKNOWN")).thenReturn(Optional.empty());
        double dist = utilityService.getAirportDistance("UNKNOWN", "LIN");
        assertEquals(-1, dist);
    }

    @Test
    void testGetNearbyAirports_Success() {
        Aeroporto target = new Aeroporto();
        target.setCodiceIATA("FCO");
        target.setLatitudine(41.8);
        target.setLongitudine(12.2);

        Aeroporto nearby = new Aeroporto();
        nearby.setCodiceIATA("CIA"); 
        nearby.setLatitudine(41.7);
        nearby.setLongitudine(12.5);

        Aeroporto far = new Aeroporto();
        far.setCodiceIATA("JFK");
        far.setLatitudine(40.6);
        far.setLongitudine(-73.7);

        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(target));
        when(aeroportoRepository.findAll()).thenReturn(List.of(target, nearby, far));

        List<Aeroporto> result = utilityService.getNearbyAirports("FCO");
        
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals("CIA", result.get(0).getCodiceIATA());
    }

    @Test
    void testGetNearbyAirports_NotFound() {
        when(aeroportoRepository.findById("UNKNOWN")).thenReturn(Optional.empty());
        List<Aeroporto> result = utilityService.getNearbyAirports("UNKNOWN");
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetJetAvailability_JetNotFound() {
        when(jetRepository.findById("UNKNOWN")).thenReturn(Optional.empty());
        boolean available = utilityService.getJetAvailability("UNKNOWN", LocalDateTime.now());
        assertFalse(available);
    }

    @Test
    void testGetJetAvailability_JetInStandby() {
        Jet jet = new Jet();
        jet.setId("STANDBY_JET");
        jet.setStatus("STANDBY");
        
        when(jetRepository.findById("STANDBY_JET")).thenReturn(Optional.of(jet));
        boolean available = utilityService.getJetAvailability("STANDBY_JET", LocalDateTime.now());
        assertFalse(available);
    }

    @Test
    void testGetJetAvailability_WhenFree() {
        Jet jet = new Jet();
        jet.setId("JET1");
        
        when(jetRepository.findById("JET1")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJetAndDataBetween(any(), any(), any())).thenReturn(List.of());

        boolean available = utilityService.getJetAvailability("JET1", LocalDateTime.now());
        assertTrue(available);
    }

    @Test
    void testSearch_WithRepositioning() {
        Aeroporto origin = new Aeroporto();
        origin.setCodiceIATA("FCO");
        origin.setLatitudine(41.8);
        origin.setLongitudine(12.2);

        Aeroporto dest = new Aeroporto();
        dest.setCodiceIATA("LIN");
        dest.setLatitudine(45.4);
        dest.setLongitudine(9.2);

        Aeroporto base = new Aeroporto();
        base.setCodiceIATA("NAP");
        base.setLatitudine(40.8);
        base.setLongitudine(14.2);

        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(origin));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(dest));

        Jet jet = new Jet();
        jet.setId("JET_REPOS");
        jet.setAeroportoBase(base);
        
        ModelloJet mod = new ModelloJet();
        mod.setNome("LongRange");
        mod.setAutonomia(10000.0);
        mod.setNumPasseggeri(8);
        mod.setValore(50000000.0);
        mod.setConsumo(200.0);
        mod.setVelocita(900.0);
        jet.setModello(mod);
        jet.setPagaPilota(40000.0);

        when(jetRepository.findAll()).thenReturn(List.of(jet));
        when(jetRepository.findById("JET_REPOS")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJetAndDataBetween(any(), any(), any())).thenReturn(List.of());

        List<OptimizationDto> results = utilityService.search("FCO", "LIN", LocalDateTime.now(), 5);
        
        assertFalse(results.isEmpty());
        assertEquals("JET_REPOS", results.get(0).jetId());
        assertTrue(results.get(0).duration() > 0);
    }

    @Test
    void testSearch_RequestExceedsCapacity_ReturnsEmpty() {
        Aeroporto origin = new Aeroporto();
        origin.setCodiceIATA("FCO");
        origin.setLatitudine(41.8);
        origin.setLongitudine(12.2);
        Aeroporto dest = new Aeroporto();
        dest.setCodiceIATA("LIN");
        dest.setLatitudine(45.4);
        dest.setLongitudine(9.2);

        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(origin));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(dest));

        Jet jet = new Jet();
        jet.setId("SMALL_JET");
        ModelloJet mod = new ModelloJet();
        mod.setNumPasseggeri(2); 
        mod.setAutonomia(1000.0);
        mod.setValore(1000.0);
        mod.setConsumo(10.0);
        mod.setVelocita(500.0);
        jet.setModello(mod);
        jet.setPagaPilota(100.0);

        when(jetRepository.findAll()).thenReturn(List.of(jet));
        when(jetRepository.findById("SMALL_JET")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJetAndDataBetween(any(), any(), any())).thenReturn(List.of());

        // Richiesta di 100 passeggeri su un jet da 2: deve tornare vuoto
        List<OptimizationDto> results = utilityService.search("FCO", "LIN", LocalDateTime.now(), 100);
        
        assertTrue(results.isEmpty());
    }

    @Test
    void testSearch_SameDepartureAndArrival_ReturnsEmpty() {
        // Test di ricerca con stessa partenza e arrivo: deve tornare vuoto immediatamente
        List<OptimizationDto> results = utilityService.search("FCO", "FCO", LocalDateTime.now(), 4);
        assertTrue(results.isEmpty());
    }

}
