package com.jetly.backend.service;

import com.jetly.backend.dto.*;
import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.model.*;
import com.jetly.backend.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class OwnerServiceTest {

    @Mock private JetRepository jetRepository;
    @Mock private VoloRepository voloRepository;
    @Mock private AeroportoRepository aeroportoRepository;
    @Mock private ModelloJetRepository modelloJetRepository;
    @Mock private UtenteRepository utenteRepository;

    @InjectMocks
    private OwnerServiceImpl ownerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- CASE ADD JET ---

    @Test
    void testAddJet_FullVerification_ArgThat() {
        JetDto dto = new JetDto("J1", "Cessna", 4, "FCO", "owner1", "AVAILABLE");
        
        Aeroporto fco = new Aeroporto(); fco.setCodiceIATA("FCO");
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(fco));
        
        ModelloJet m = new ModelloJet(); m.setNome("Cessna"); m.setNumPasseggeri(4);
        when(modelloJetRepository.findAll()).thenReturn(List.of(m));
        
        Utente owner = new Utente(); owner.setId("owner1");
        when(utenteRepository.findById("owner1")).thenReturn(Optional.of(owner));

        ownerService.addJet(dto);

        // Verification with argThat to kill ALL VoidMethodCallMutator & Setter mutations
        verify(jetRepository).save(argThat(jet -> 
            "J1".equals(jet.getId()) &&
            "AVAILABLE".equals(jet.getStatus()) &&
            3000.0 == jet.getPagaPilota() &&
            "FCO".equals(jet.getAeroportoBase().getCodiceIATA()) &&
            "Cessna".equals(jet.getModello().getNome()) &&
            "owner1".equals(jet.getIdProprietario().getId())
        ));
    }

    @Test
    void testAddJet_ExceptionCases() {
        JetDto dto = new JetDto("J1", "Cessna", 4, "FCO", "owner1", "AVAILABLE");
        
        // 1. Airport not found
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.empty());
        assertThrows(BusinessLogicException.class, () -> ownerService.addJet(dto));
        
        // 2. Model not found
        Aeroporto fco = new Aeroporto(); fco.setCodiceIATA("FCO");
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(fco));
        when(modelloJetRepository.findAll()).thenReturn(List.of());
        assertThrows(BusinessLogicException.class, () -> ownerService.addJet(dto));
        
        // 3. Owner not found (when provided)
        ModelloJet m = new ModelloJet(); m.setNome("Cessna");
        when(modelloJetRepository.findAll()).thenReturn(List.of(m));
        when(utenteRepository.findById("owner1")).thenReturn(Optional.empty());
        assertThrows(BusinessLogicException.class, () -> ownerService.addJet(dto));
    }

    // --- CASE DASHBOARD & METRICS ---

    @Test
    void testGetDashboardStats_ExhaustiveMetrics() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0);
        
        Utente owner = new Utente(); owner.setId("owner1");
        Jet jet = new Jet(); jet.setId("J1");
        
        // Setup 10 flights with unique costs/durations
        List<Volo> flights = new ArrayList<>();
        double expectedEarnings = 0;
        int expectedCompleted = 0;
        double expectedHours = 0;
        
        for (int i = 0; i < 10; i++) {
            Volo v = new Volo();
            v.setId("V" + i);
            v.setJet(jet);
            v.setCosto(200.0 + i); 
            v.setDurata(1.0 + i);
            
            if (i < 4) { // Past Month (v0, v1, v2, v3) -> Counts for Completed/Hours
                v.setData(monthStart.minusDays(i + 1));
                expectedCompleted++;
                expectedHours += v.getDurata();
            } else if (i < 8) { // Current Month (v4, v5, v6, v7) -> Counts for both
                v.setData(monthStart.plusDays(i));
                if (v.getData().isAfter(now)) v.setData(now.minusSeconds(1));
                expectedEarnings += v.getCosto();
                expectedCompleted++;
                expectedHours += v.getDurata();
            } else { // Future Month (v8, v9) -> Counts for Earnings if same month
                v.setData(now.plusDays(i));
                expectedEarnings += v.getCosto();
            }
            
            Utente u = new Utente(); u.setId("U" + (i % 2)); // 2 unique users
            v.setUtente(u);
            flights.add(v);
        }

        when(utenteRepository.findById("owner1")).thenReturn(Optional.of(owner));
        when(jetRepository.findByIdProprietario(owner)).thenReturn(List.of(jet));
        when(voloRepository.findByJet(jet)).thenReturn(flights);
        when(voloRepository.findAll()).thenReturn(flights);

        OwnerDashboardDto stats = ownerService.getDashboardStats("owner1");

        assertEquals(expectedEarnings, stats.monthlyEarnings(), 0.01);
        assertEquals(expectedCompleted, stats.completedFlights());
        assertEquals(expectedHours, stats.flightHours(), 0.01);
        assertEquals(2, stats.newCustomers());
        
        // Verify Sorted & Limit
        assertEquals(5, stats.recentActivities().size());
        assertTrue(stats.recentActivities().get(0).timestamp().isAfter(stats.recentActivities().get(1).timestamp()));
        
        // Kill formatCustomerName mutation: check if names are NOT empty
        assertFalse(stats.recentActivities().get(0).customerName().isEmpty());
        assertNotEquals("N/A", stats.recentActivities().get(0).customerName());
    }

    @Test
    void testGetDashboardStats_OwnerNotFound() {
        when(utenteRepository.findById("unknown")).thenReturn(Optional.empty());
        assertThrows(BusinessLogicException.class, () -> ownerService.getDashboardStats("unknown"));
    }

    // --- CASE MAPPING & DEFAULTS ---

    @ParameterizedTest
    @MethodSource("provideMappingData")
    void testMapping_ExhaustiveNulls(String nome, String baseIATA, String ownerId, String expectedNome, String expectedBase, String expectedOwner) {
        Jet jet = new Jet();
        jet.setId("JET");
        jet.setStatus("STATUS");

        if (nome != null) {
            ModelloJet m = new ModelloJet(); m.setNome(nome); m.setNumPasseggeri(10);
            jet.setModello(m);
        }
        if (baseIATA != null) {
            Aeroporto a = new Aeroporto(); a.setCodiceIATA(baseIATA);
            jet.setAeroportoBase(a);
        }
        if (ownerId != null) {
            Utente u = new Utente(); u.setId(ownerId);
            jet.setIdProprietario(u);
        }

        when(jetRepository.findAll()).thenReturn(List.of(jet));
        List<JetDto> result = ownerService.getJetList();
        JetDto dto = result.get(0);

        assertEquals(expectedNome, dto.nomeModello());
        assertEquals(expectedBase, dto.aeroportoBaseIATA());
        assertEquals(expectedOwner, dto.username());
    }

    private static Stream<Arguments> provideMappingData() {
        return Stream.of(
            Arguments.of("Cessna", "FCO", "owner1", "Cessna", "FCO", "owner1"),
            Arguments.of(null, "FCO", "owner1", "Unknown", "FCO", "owner1"),
            Arguments.of("Cessna", null, "owner1", "Cessna", "N/A", "owner1"),
            Arguments.of("Cessna", "FCO", null, "Cessna", "FCO", "N/A"),
            Arguments.of(null, null, null, "Unknown", "N/A", "N/A")
        );
    }

    @Test
    void testToggleStandBy_StateStability() {
        Jet jet = new Jet();
        jet.setId("J1");
        jet.setStatus("AVAILABLE");
        when(jetRepository.findById("J1")).thenReturn(Optional.of(jet));

        // 1. Available -> Standby
        ownerService.toggleStandBy("J1");
        
        org.mockito.ArgumentCaptor<Jet> captor = org.mockito.ArgumentCaptor.forClass(Jet.class);
        verify(jetRepository, atLeastOnce()).save(captor.capture());
        assertEquals("STANDBY", captor.getValue().getStatus());

        // 2. Standby -> Available
        reset(jetRepository);
        when(jetRepository.findById("J1")).thenReturn(Optional.of(captor.getValue()));
        ownerService.toggleStandBy("J1");
        
        verify(jetRepository).save(argThat(j -> "AVAILABLE".equals(j.getStatus())));
    }

    @Test
    void testToggleStandBy_JetNotFound() {
        when(jetRepository.findById("J1")).thenReturn(Optional.empty());
        assertThrows(BusinessLogicException.class, () -> ownerService.toggleStandBy("J1"));
    }

    @Test
    void testGetJetDetails_FutureOnly() {
        Jet jet = new Jet(); jet.setId("J1");
        ModelloJet m = new ModelloJet(); m.setNome("Cessna"); m.setNumPasseggeri(4);
        jet.setModello(m);
        
        Aeroporto fco = new Aeroporto(); fco.setCodiceIATA("FCO");
        jet.setAeroportoBase(fco);
        jet.setPagaPilota(3000.0);
        
        LocalDateTime longFuture = LocalDateTime.now().plusYears(10);
        LocalDateTime longPast = LocalDateTime.now().minusYears(10);
        
        Volo pastVolo = new Volo(); 
        pastVolo.setId("V_PAST");
        pastVolo.setData(longPast); 
        pastVolo.setJet(jet);
        pastVolo.setPosti(4); pastVolo.setCosto(100.0); pastVolo.setDurata(1.0);
        pastVolo.setIATApartenza(fco); pastVolo.setIATAarrivo(fco);
        
        Volo futureVolo = new Volo(); 
        futureVolo.setId("V_FUTURE");
        futureVolo.setData(longFuture); 
        futureVolo.setJet(jet);
        futureVolo.setPosti(4); futureVolo.setCosto(200.0); futureVolo.setDurata(2.0);
        futureVolo.setIATApartenza(fco); futureVolo.setIATAarrivo(fco);
        
        when(jetRepository.findById("J1")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJet(jet)).thenReturn(Arrays.asList(pastVolo, futureVolo));

        JetDetailsDto details = ownerService.getJetDetails("J1");
        
        assertNotNull(details);
        assertEquals("Cessna", details.nomeModello());
        assertEquals("FCO", details.baseAirport());
        assertEquals(1, details.upcomingFlights().size());
        assertEquals(longFuture, details.upcomingFlights().get(0).data());
    }

    @Test
    void testGetJetDetails_NullMappings() {
        Jet jet = new Jet(); jet.setId("J_NULL");
        jet.setPagaPilota(0.0); // Fix NPE for null mapping test
        when(jetRepository.findById("J_NULL")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJet(jet)).thenReturn(List.of());

        JetDetailsDto details = ownerService.getJetDetails("J_NULL");
        assertEquals("Unknown", details.nomeModello());
        assertEquals("N/A", details.baseAirport());
        assertEquals(0, details.numPasseggeri());
    }

    @Test
    void testGetJetList_Empty() {
        when(jetRepository.findAll()).thenReturn(List.of());
        assertTrue(ownerService.getJetList().isEmpty());
    }

    @Test
    void testGetFlightList() {
        Volo v = new Volo(); v.setId("V1");
        v.setPosti(4); v.setCosto(100.0); v.setDurata(1.0); v.setData(LocalDateTime.now());
        when(voloRepository.findAll()).thenReturn(List.of(v));
        
        List<FlightDto> result = ownerService.getFlightList();
        assertEquals(1, result.size());
        assertEquals("V1", result.get(0).id());
    }

    @Test
    void testGetJetModels() {
        ModelloJet m = new ModelloJet(); m.setNome("Cessna");
        when(modelloJetRepository.findAll()).thenReturn(List.of(m));
        
        List<String> result = ownerService.getJetModels();
        assertEquals(List.of("Cessna"), result);
    }

    @Test
    void testRemoveJet() {
        Jet jet = new Jet();
        jet.setId("J1");
        when(jetRepository.findById("J1")).thenReturn(Optional.of(jet));
        when(voloRepository.findByJet(jet)).thenReturn(new ArrayList<>()); // Nessun volo programmato

        ownerService.removeJet("J1");
        verify(jetRepository).delete(jet);
    }

    @Test
    void testAddJet_Success() {
        JetDto dto = new JetDto("J1", "Cessna", 4, "FCO", "owner1", "AVAILABLE");
        
        ModelloJet m = new ModelloJet(); m.setNome("Cessna"); m.setNumPasseggeri(4);
        Aeroporto a = new Aeroporto(); a.setCodiceIATA("FCO");
        Utente u = new Utente(); u.setId("owner1");
        
        when(modelloJetRepository.findAll()).thenReturn(List.of(m));
        when(aeroportoRepository.findById("FCO")).thenReturn(Optional.of(a));
        when(utenteRepository.findById("owner1")).thenReturn(Optional.of(u));
        
        ownerService.addJet(dto);
        
        verify(jetRepository).save(any(Jet.class));
    }

    @ParameterizedTest
    @MethodSource("provideUserNames")
    void testFormatCustomerName_Exhaustive(String nome, String cognome, String id, String expected) {
        Utente u = new Utente();
        u.setId(id);
        u.setNome(nome);
        u.setCognome(cognome);
        
        // We test via getDashboardStats or exposing the method if it was public. 
        // Since it's private, we use a trick: getDashboardStats with one flight.
        Jet jet = new Jet(); jet.setId("J1");
        Utente owner = new Utente(); owner.setId("owner1");
        Volo v = new Volo(); v.setId("V1"); v.setUtente(u); v.setJet(jet); v.setData(LocalDateTime.now());
        
        when(utenteRepository.findById("owner1")).thenReturn(Optional.of(owner));
        when(jetRepository.findByIdProprietario(owner)).thenReturn(List.of(jet));
        when(voloRepository.findByJet(jet)).thenReturn(List.of(v));
        when(voloRepository.findAll()).thenReturn(List.of(v));

        OwnerDashboardDto stats = ownerService.getDashboardStats("owner1");
        assertEquals(expected, stats.recentActivities().get(0).customerName());
    }

    private static Stream<Arguments> provideUserNames() {
        return Stream.of(
            Arguments.of("Mario", "Rossi", "U1", "Mario Rossi"),
            Arguments.of(null, "Rossi", "U1", "U1"),
            Arguments.of("Mario", null, "U1", "U1"),
            Arguments.of(" ", "Rossi", "U1", "U1"),
            Arguments.of(null, null, "U1", "U1")
        );
    }
}
