package com.jetly.backend.service;

import com.jetly.backend.dto.ActivityDto;
import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.dto.JetDetailsDto;
import com.jetly.backend.dto.JetDto;
import com.jetly.backend.dto.OwnerDashboardDto;
import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.interfaces.OwnerService;
import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Jet;
import com.jetly.backend.model.ModelloJet;
import com.jetly.backend.model.Utente;
import com.jetly.backend.model.Volo;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.JetRepository;
import com.jetly.backend.repository.ModelloJetRepository;
import com.jetly.backend.repository.UtenteRepository;
import com.jetly.backend.repository.VoloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OwnerServiceImpl implements OwnerService {

    private final JetRepository jetRepo;
    private final VoloRepository voloRepo;
    private final AeroportoRepository airportRepo;
    private final ModelloJetRepository modelloJetRepo;
    private final UtenteRepository utenteRepo;

    @Autowired
    public OwnerServiceImpl(final JetRepository jetRepo, final VoloRepository voloRepo, final AeroportoRepository airportRepo, 
                             final ModelloJetRepository modelloJetRepo,
                             final UtenteRepository utenteRepo) {
        this.jetRepo = jetRepo;
        this.voloRepo = voloRepo;
        this.airportRepo = airportRepo;
        this.modelloJetRepo = modelloJetRepo;
        this.utenteRepo = utenteRepo;
    }

    @Override
    public List<JetDto> getJetList() {
        return jetRepo.findAll().stream()
                .map(this::mapToJetDto)
                .collect(Collectors.toList());
    }

    private JetDto mapToJetDto(final Jet jet) {
        final ModelloJet modello = jet.getModello();
        final Aeroporto base = jet.getAeroportoBase();
        final Utente owner = jet.getIdProprietario();
        
        final String ownerUsername = owner != null ? owner.getId() : "N/A";
        final String baseIATA = base != null ? base.getCodiceIATA() : "N/A";
        final String nomeModello = modello != null ? modello.getNome() : "Unknown";
        final int numPasseggeri = modello != null ? modello.getNumPasseggeri() : 0;

        return new JetDto(
                jet.getId(),
                nomeModello,
                numPasseggeri,
                baseIATA,
                ownerUsername,
                jet.getStatus()
        );
    }

    @Override
    public List<FlightDto> getFlightList() {
        return voloRepo.findAll().stream()
                .map(this::mapToFlightDto)
                .collect(Collectors.toList());
    }

    private FlightDto mapToFlightDto(final Volo volo) {
        final Jet jet = volo.getJet();
        final String jetId = jet != null ? jet.getId() : "N/A";
        
        final Aeroporto dep = volo.getIATApartenza();
        final Aeroporto arr = volo.getIATAarrivo();
        
        final String from = dep != null ? dep.getCodiceIATA() : "N/A";
        final String to = arr != null ? arr.getCodiceIATA() : "N/A";

        return new FlightDto(
                volo.getId(),
                from,
                to,
                volo.getData(),
                volo.getDurata(),
                volo.getCosto(),
                volo.getPosti(),
                jetId
        );
    }

    @Override
    public void addJet(final JetDto jetDto) {
        final Jet jet = new Jet();
        jet.setId(jetDto.id());
        
        final Aeroporto base = airportRepo.findById(jetDto.aeroportoBaseIATA())
                .orElseThrow(() -> new BusinessLogicException("Aeroporto base non trovato: " + jetDto.aeroportoBaseIATA()));
        jet.setAeroportoBase(base);
        
        final String modelName = jetDto.nomeModello();
        final ModelloJet modello = modelloJetRepo.findAll().stream()
                .filter(m -> m.getNome().equalsIgnoreCase(modelName))
                .findFirst().orElseThrow(() -> new BusinessLogicException("Modello jet non trovato: " + modelName));
        
        jet.setModello(modello);
        
        final String username = jetDto.username();
        if (username != null) {
            final Utente owner = utenteRepo.findById(username)
                .orElseThrow(() -> new BusinessLogicException("Proprietario non trovato: " + username));
            jet.setIdProprietario(owner);
        }
        
        jet.setPagaPilota(3000.0); 
        jet.setStatus("AVAILABLE");
        jetRepo.save(jet);
    }

    @Override
    public void removeJet(final String jetId) {
        final Jet jet = jetRepo.findById(jetId)
                .orElseThrow(() -> new BusinessLogicException("Jet non trovato: " + jetId));
        
        final List<Volo> upcomingFlights = voloRepo.findByJet(jet).stream()
                .filter(v -> v.getData().isAfter(LocalDateTime.now()))
                .collect(Collectors.toList());
        
        if (!upcomingFlights.isEmpty()) {
            throw new BusinessLogicException("Impossibile rimuovere il jet: ci sono " + upcomingFlights.size() + " voli programmati per il futuro.");
        }
        
        jetRepo.delete(jet);
    }

    @Override
    public void toggleStandBy(final String jetId) {
        final Jet jet = jetRepo.findById(jetId)
                .orElseThrow(() -> new BusinessLogicException("Jet non trovato: " + jetId));
        
        final String currentStatus = jet.getStatus();
        jet.setStatus("STANDBY".equals(currentStatus) ? "AVAILABLE" : "STANDBY");
        jetRepo.save(jet);
    }

    @Override
    public JetDetailsDto getJetDetails(final String jetId) {
        final Jet jet = jetRepo.findById(jetId)
                .orElseThrow(() -> new BusinessLogicException("Jet non trovato: " + jetId));

        final List<FlightDto> flights = voloRepo.findByJet(jet).stream()
                .filter(v -> v.getData().isAfter(LocalDateTime.now()))
                .map(this::mapToFlightDto)
                .collect(Collectors.toList());

        final ModelloJet modello = jet.getModello();
        final Aeroporto base = jet.getAeroportoBase();
        final String baseIATA = base != null ? base.getCodiceIATA() : "N/A";
        final String nomeModello = modello != null ? modello.getNome() : "Unknown";
        final int numPasseggeri = modello != null ? modello.getNumPasseggeri() : 0;

        return new JetDetailsDto(
                jet.getId(),
                nomeModello,
                numPasseggeri,
                baseIATA,
                jet.getPagaPilota(),
                flights
        );
    }

    @Override
    public OwnerDashboardDto getDashboardStats(final String username) {
        final Utente owner = utenteRepo.findById(username)
                .orElseThrow(() -> new BusinessLogicException("Proprietario non trovato: " + username));

        final List<Jet> ownerJets = jetRepo.findByIdProprietario(owner);
        final List<JetDto> jetDtos = ownerJets.stream()
                .map(this::mapToJetDto)
                .collect(Collectors.toList());

        final DashboardMetrics metrics = calculateDashboardMetrics(ownerJets);
        final List<ActivityDto> recentActivities = mapToRecentActivities(ownerJets);

        return new OwnerDashboardDto(
                metrics.getMonthlyEarnings(),
                metrics.getCompletedFlights(),
                metrics.getFlightHours(),
                metrics.getUniqueCustomers(),
                jetDtos,
                recentActivities
        );
    }

    private DashboardMetrics calculateDashboardMetrics(final List<Jet> jets) {
        final DashboardMetrics metrics = new DashboardMetrics();
        final LocalDateTime now = LocalDateTime.now();
        final LocalDateTime monthStart = now.withDayOfMonth(1).withHour(0).withMinute(0);
        final Set<String> uniqueCustomers = new HashSet<>();

        double earnings = 0;
        int completed = 0;
        double hours = 0;

        for (final Jet jet : jets) {
            final List<Volo> voliJet = voloRepo.findByJet(jet);
            for (final Volo volo : voliJet) {
                final LocalDateTime flightDate = volo.getData();
                if (flightDate.isAfter(monthStart)) {
                    earnings += volo.getCosto();
                }
                
                if (flightDate.isBefore(now)) {
                    completed++;
                    hours += volo.getDurata();
                    final Utente user = volo.getUtente();
                    if (user != null) {
                        uniqueCustomers.add(user.getId());
                    }
                }
            }
        }
        
        metrics.setMonthlyEarnings(earnings);
        metrics.setCompletedFlights(completed);
        metrics.setFlightHours(hours);
        metrics.setUniqueCustomers(uniqueCustomers.size());
        
        return metrics;
    }

    private List<ActivityDto> mapToRecentActivities(final List<Jet> ownerJets) {
        final List<String> ownerJetIds = ownerJets.stream().map(Jet::getId).collect(Collectors.toList());
        return voloRepo.findAll().stream()
                .filter(v -> {
                    final Jet jet = v.getJet();
                    return jet != null && ownerJetIds.contains(jet.getId());
                })
                .sorted((v1, v2) -> v2.getData().compareTo(v1.getData()))
                .limit(5)
                .map(this::mapToActivityDto)
                .collect(Collectors.toList());
    }

    private ActivityDto mapToActivityDto(final Volo volo) {
        final Utente user = volo.getUtente();
        final Jet jet = volo.getJet();
        final String jetId = jet != null ? jet.getId() : "N/A";
        
        final Aeroporto dep = volo.getIATApartenza();
        final Aeroporto arr = volo.getIATAarrivo();
        
        final String from = dep != null ? dep.getCodiceIATA() : "N/A";
        final String to = arr != null ? arr.getCodiceIATA() : "N/A";
        
        return new ActivityDto(
            "Prenotazione Ricevuta",
            formatCustomerName(user),
            jetId,
            from,
            to,
            volo.getData()
        );
    }

    private String formatCustomerName(final Utente user) {
        String result = "Anonimo";
        if (user != null) {
            final String firstName = user.getNome();
            final String lastName = user.getCognome();
            
            if (firstName != null && !firstName.isBlank() && lastName != null && !lastName.isBlank()) {
                result = firstName + " " + lastName;
            } else if (user.getId() != null) {
                result = user.getId();
            }
        }
        return result;
    }

    /**
     * Inner class per il raggruppamento delle metriche della dashboard.
     */
    private static final class DashboardMetrics {
        private double monthlyEarnings;
        private int completedFlights;
        private double flightHours;
        private int uniqueCustomers;

        private DashboardMetrics() {
        }

        public double getMonthlyEarnings() { return monthlyEarnings; }
        public void setMonthlyEarnings(final double val) { this.monthlyEarnings = val; }
        public int getCompletedFlights() { return completedFlights; }
        public void setCompletedFlights(final int val) { this.completedFlights = val; }
        public double getFlightHours() { return flightHours; }
        public void setFlightHours(final double val) { this.flightHours = val; }
        public int getUniqueCustomers() { return uniqueCustomers; }
        public void setUniqueCustomers(final int val) { this.uniqueCustomers = val; }
    }

    @Override
    public List<String> getJetModels() {
        return modelloJetRepo.findAll().stream()
                .map(ModelloJet::getNome)
                .collect(Collectors.toList());
    }
}
