package com.jetly.backend.service;

import com.jetly.backend.dto.OptimizationDto;
import com.jetly.backend.interfaces.UtilityService;
import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Volo;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.JetRepository;
import com.jetly.backend.repository.VoloRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UtilityServiceImpl implements UtilityService {

    private static final Logger logger = LoggerFactory.getLogger(UtilityServiceImpl.class);

    private final AeroportoRepository aeroportoRepository;
    private final JetRepository jetRepository;
    private final VoloRepository voloRepository;

    // Configurabili
    private static final double MAX_NEARBY_DISTANCE_KM = 500.0;
    private static final int BUFFER_HOURS = 3;

    @Autowired
    public UtilityServiceImpl(AeroportoRepository aeroportoRepository,
            JetRepository jetRepository,
            VoloRepository voloRepository) {
        this.aeroportoRepository = aeroportoRepository;
        this.jetRepository = jetRepository;
        this.voloRepository = voloRepository;
    }

    // =========================
    // DISTANZA TRA AEROPORTI
    // =========================
    @Override
    public double getAirportDistance(String from, String to) {
        Optional<Aeroporto> a1 = aeroportoRepository.findById(from);
        Optional<Aeroporto> a2 = aeroportoRepository.findById(to);

        if (a1.isEmpty() || a2.isEmpty()) {
            logger.warn("Airport not found: {} or {}", from, to);
            return -1;
        }

        return calculateHaversine(
                a1.get().getLatitudine(),
                a1.get().getLongitudine(),
                a2.get().getLatitudine(),
                a2.get().getLongitudine());
    }

    // =========================
    // AEROPORTI VICINI
    // =========================
    @Override
    public List<Aeroporto> getNearbyAirports(String airportIATA) {
        return aeroportoRepository.findById(airportIATA)
                .map(target -> aeroportoRepository.findAll().stream()
                        .filter(a -> !a.getCodiceIATA().equals(airportIATA))
                        .filter(a -> calculateHaversine(
                                target.getLatitudine(),
                                target.getLongitudine(),
                                a.getLatitudine(),
                                a.getLongitudine()) < MAX_NEARBY_DISTANCE_KM)
                        .collect(Collectors.toList()))
                .orElse(List.of());
    }

    // =========================
    // DISPONIBILITÀ JET
    // =========================
    @Override
    public boolean getJetAvailability(String jetId, LocalDateTime date) {
        Optional<Jet> jetOpt = jetRepository.findById(jetId);

        if (jetOpt.isEmpty())
            return false;

        Jet jet = jetOpt.get();

        if ("STANDBY".equalsIgnoreCase(jet.getStatus()))
            return false;

        LocalDateTime start = date.minusHours(BUFFER_HOURS);
        LocalDateTime end = date.plusHours(BUFFER_HOURS);

        List<Volo> conflicts = voloRepository.findByJetAndDataBetween(jet, start, end);

        return conflicts.isEmpty();
    }

    // =========================
    // OPTIMIZE
    // =========================
    @Override
    public OptimizationDto optimize(String from, String to, LocalDateTime date, int passengers) {
        return search(from, to, date, passengers)
                .stream()
                .findFirst()
                .orElse(new OptimizationDto("", "", 0, 0, 0, 0, 0, 0));
    }

    // =========================
    // SEARCH
    // =========================
    @Override
    public List<OptimizationDto> search(String from, String to, LocalDateTime date, int passengers) {

        Optional<Aeroporto> originOpt = aeroportoRepository.findById(from);
        Optional<Aeroporto> destinationOpt = aeroportoRepository.findById(to);

        if (originOpt.isEmpty() || destinationOpt.isEmpty()) {
            logger.warn("Invalid airports: {} -> {}", from, to);
            return List.of();
        }

        Aeroporto origin = originOpt.get();
        Aeroporto destination = destinationOpt.get();

        double baseDistance = calculateHaversine(
                origin.getLatitudine(),
                origin.getLongitudine(),
                destination.getLatitudine(),
                destination.getLongitudine());

        logger.info("Analytic Search started | route: {} -> {} | passengers: {}", from, to, passengers);

        return jetRepository.findAll().stream()

                // ✔ Disponibilità
                .filter(j -> getJetAvailability(j.getId(), date))

                // ✔ Autonomia
                .filter(j -> canPerformFlight(j, origin, baseDistance))

                // ✔ Costruzione risultato
                .map(j -> buildOptimization(j, origin, baseDistance, passengers))

                .filter(dto -> dto != null)

                // ✔ Ordinamento per PREZZO (Crescente)
                .sorted(Comparator.comparingDouble(OptimizationDto::price))

                .limit(5)

                .collect(Collectors.toList());
    }

    // =========================
    // AUTONOMIA
    // =========================
    private boolean canPerformFlight(Jet j, Aeroporto origin, double baseDistance) {

        double reposition = 0;

        if (j.getAeroportoBase() != null &&
                !j.getAeroportoBase().getCodiceIATA().equals(origin.getCodiceIATA())) {

            reposition = calculateHaversine(
                    j.getAeroportoBase().getLatitudine(),
                    j.getAeroportoBase().getLongitudine(),
                    origin.getLatitudine(),
                    origin.getLongitudine());
        }

        return (baseDistance + reposition) <= j.getModello().getAutonomia();
    }

    // =========================
    // COSTRUZIONE DTO
    // =========================

    private OptimizationDto buildOptimization(Jet j, Aeroporto origin, double baseDistance, int passengersRequested) {

        double reposition = 0;

        if (j.getAeroportoBase() != null &&
                !j.getAeroportoBase().getCodiceIATA().equals(origin.getCodiceIATA())) {

            reposition = calculateHaversine(
                    j.getAeroportoBase().getLatitudine(),
                    j.getAeroportoBase().getLongitudine(),
                    origin.getLatitudine(),
                    origin.getLongitudine());
        }

        double jetVelocita = j.getModello().getVelocita();
        double totalDistance = baseDistance + reposition;

        // ⏱ Calcolo durate analitiche
        double totalDuration = totalDistance / jetVelocita;
        double flightDuration = baseDistance / jetVelocita;

        // capacità insufficiente
        if (j.getModello().getNumPasseggeri() < passengersRequested) {
            return null;
        }

        // =========================
        // COSTI
        // =========================

        // 1. Carburante (L/100km * Prezzo Carburante 2.0€/L)
        double fuelCost = (totalDistance / 100.0) * j.getModello().getConsumo() * 2.0;

        // 2. Equipaggio (Paga Oraria)
        double crewCost = totalDuration * j.getPagaPilota();

        // 3. Ammortamento (Valore Jet / 20.000 ore vita totale)
        double amortization = (totalDuration * j.getModello().getValore()) / 20000.0;

        double totalCost = fuelCost + crewCost + amortization;

        // =========================
        // PREZZO
        // =========================
        double markup = calculateMarkup(j, flightDuration, reposition);
        double price = totalCost * markup;

        double profit = price - totalCost;

        // =========================
        // SCORE
        // =========================
        double score = calculateScore(j, price, reposition);

        return new OptimizationDto(
                j.getId(),
                j.getModello().getNome(),
                price,
                passengersRequested,
                profit,
                totalCost,
                flightDuration,
                score);
    }

    // =========================
    // MARKUP
    // =========================
    private double calculateMarkup(Jet j, double duration, double reposition) {

        double markup;

        // 1. ZONA LOGISTICA
        if (reposition < 100) {
            markup = 1.30; // Prossimità: Alta marginalità
        } else if (reposition <= 600) {
            markup = 1.45; // Penalità: Disincentivo inefficienza
        } else {
            markup = 1.20; // Mitigazione: Recupero competitività
        }

        // 2. Jet grandi
        if (j.getModello().getNumPasseggeri() > 10) {
            markup += 0.10;
        }

        // 3. PROTEZIONE MARGINE MINIMO
        return Math.max(markup, 1.10);
    }

    // =========================
    // SCORE
    // =========================
    private double calculateScore(Jet j, double price, double reposition) {

        // 1. Fattore Logistico (50%): Quadratica sulla distanza
        double maxReposition = 2000.0;
        double ratio = Math.max(0, 1.0 - (reposition / maxReposition));
        double logisticsFactor = Math.pow(ratio, 2) * 50.0;

        // 2. Fattore Economico (40%): Premia i prezzi bassi
        double economicFactor = Math.max(0, (1.0 - (price / 25000.0)) * 40.0);

        // 3. Fattore Comfort (10%): Capienza (più posti = più valore)
        double comfortFactor = Math.min(j.getModello().getNumPasseggeri() * 0.5, 10.0);

        double totalScore = logisticsFactor + economicFactor + comfortFactor;

        return Math.round(totalScore * 100.0) / 100.0;
    }

    // =========================
    // HAVERSINE
    // =========================
    private double calculateHaversine(double lat1, double lon1, double lat2, double lon2) {

        final int R = 6371;

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}
