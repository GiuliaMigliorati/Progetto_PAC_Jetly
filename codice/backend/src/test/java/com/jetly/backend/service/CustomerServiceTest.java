package com.jetly.backend.service;

import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.interfaces.UtilityService;
import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Utente;
import com.jetly.backend.model.Volo;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.JetRepository;
import com.jetly.backend.repository.UtenteRepository;
import com.jetly.backend.repository.VoloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {

    @Mock
    private VoloRepository voloRepository;
    @Mock
    private JetRepository jetRepository;
    @Mock
    private AeroportoRepository aeroportoRepository;
    @Mock
    private UtilityService utilityService;
    @Mock
    private UtenteRepository utenteRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(utenteRepository.findById(anyString())).thenReturn(Optional.of(new Utente()));
    }

    @Test
    void testBookFlight_PastDate_ThrowsException() {
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1);
        assertThrows(BusinessLogicException.class, () -> 
            customerService.bookFlight("JET1", "FCO", "LIN", pastDate, 4, "testuser")
        );
    }

    @Test
    void testBookFlight_SameAirports_ThrowsException() {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);
        assertThrows(BusinessLogicException.class, () -> 
            customerService.bookFlight("JET1", "FCO", "FCO", futureDate, 4, "testuser")
        );
    }

    @Test
    void testBookFlight_NoJetsAvailable_ThrowsException() {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);
        
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(new Aeroporto()));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(new Aeroporto()));
        when(utilityService.getAirportDistance(anyString(), anyString())).thenReturn(500.0);
        when(jetRepository.findById("JET_NOT_FOUND")).thenReturn(Optional.empty());

        assertThrows(BusinessLogicException.class, () -> 
            customerService.bookFlight("JET_NOT_FOUND", "FCO", "LIN", futureDate, 4, "testuser")
        );
    }

    @Test
    void testBookFlight_Success() {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1);
        
        Aeroporto fco = new Aeroporto();
        fco.setCodiceIATA("FCO");
        Aeroporto lin = new Aeroporto();
        lin.setCodiceIATA("LIN");
        
        com.jetly.backend.model.ModelloJet modello = new com.jetly.backend.model.ModelloJet();
        modello.setNumPasseggeri(10);
        modello.setAutonomia(2000.0);
        modello.setValore(10000000.0);
        modello.setConsumo(500.0);

        Jet jet = new Jet();
        jet.setId("JET1");
        jet.setModello(modello);
        
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(fco));
        when(aeroportoRepository.findById("LIN")).thenReturn(Optional.of(lin));
        when(utilityService.getAirportDistance("FCO", "LIN")).thenReturn(500.0);
        when(jetRepository.findById("JET1")).thenReturn(Optional.of(jet));
        when(utilityService.getJetAvailability("JET1", futureDate)).thenReturn(true);

        customerService.bookFlight("JET1", "FCO", "LIN", futureDate, 4, "testuser");

        ArgumentCaptor<Volo> captor = ArgumentCaptor.forClass(Volo.class);
        verify(voloRepository, times(1)).save(captor.capture());
        
        Volo saved = captor.getValue();
        assertEquals(4, saved.getPosti());
        assertTrue(saved.getCosto() > 0);
        assertTrue(saved.getDurata() > 0);
    }

    @Test
    void testBookFlight_JetNotAvailable_ThrowsException() {
        LocalDateTime futureDate = LocalDateTime.now().plusHours(5);
        
        when(aeroportoRepository.findById(anyString())).thenReturn(Optional.of(new Aeroporto()));
        when(utilityService.getAirportDistance(anyString(), anyString())).thenReturn(500.0);
        
        com.jetly.backend.model.ModelloJet modello = new com.jetly.backend.model.ModelloJet();
        modello.setNumPasseggeri(10);
        modello.setAutonomia(2000.0);

        Jet jet = new Jet();
        jet.setId("BUSY_JET");
        jet.setModello(modello);
        when(jetRepository.findById("BUSY_JET")).thenReturn(Optional.of(jet));
        
        when(utilityService.getJetAvailability("BUSY_JET", futureDate)).thenReturn(false);

        assertThrows(BusinessLogicException.class, () -> 
            customerService.bookFlight("BUSY_JET", "FCO", "LIN", futureDate, 2, "testuser")
        );
    }

    @Test
    void testGetFlightList_Success() {
        Utente u = new Utente();
        u.setId("testuser");
        Volo v = new Volo();
        v.setId("FL1");
        v.setUtente(u);
        
        when(utenteRepository.findById("testuser")).thenReturn(Optional.of(u));
        when(voloRepository.findByUtente(u)).thenReturn(List.of(v));

        List<FlightDto> list = customerService.getFlightList("testuser");

        assertFalse(list.isEmpty());
        assertEquals("FL1", list.get(0).id());
    }

    @Test
    void testGetFlightList_NoUser() {
        when(utenteRepository.findById("unknown")).thenReturn(Optional.empty());
        List<FlightDto> list = customerService.getFlightList("unknown");
        assertTrue(list.isEmpty());
    }

    @Test
    void testCancelFlight() {
        customerService.cancelFlight("FL1");
        verify(voloRepository).deleteById("FL1");
    }

    @Test
    void testEditFlight_Success() {
        Volo v = new Volo();
        v.setId("FL1");
        v.setPosti(2);
        when(voloRepository.findById("FL1")).thenReturn(Optional.of(v));
        
        LocalDateTime newDate = LocalDateTime.now().plusDays(5);
        FlightDto dto = new FlightDto(
            "FL1", "FCO", "JFK", newDate, 8.5, 5000.0, 4, "JET2"
        );

        customerService.editFlight("FL1", dto);

        assertEquals(4, v.getPosti());
        assertEquals(newDate, v.getData());
        assertEquals(8.5, v.getDurata());
        assertEquals(5000.0, v.getCosto());
        verify(voloRepository).save(v);
    }

    @Test
    void testEditFlight_NotFound() {
        when(voloRepository.findById("FL_UNKNOWN")).thenReturn(Optional.empty());
        FlightDto dto = new FlightDto("ID", "F", "T", LocalDateTime.now(), 1, 1, 1, "J");
        
        customerService.editFlight("FL_UNKNOWN", dto);
        verify(voloRepository, never()).save(any());
    }
}
