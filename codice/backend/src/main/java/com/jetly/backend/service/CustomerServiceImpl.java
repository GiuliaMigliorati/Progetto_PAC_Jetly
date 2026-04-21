package com.jetly.backend.service;

import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.interfaces.CustomerService;
import com.jetly.backend.interfaces.UtilityService;
import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Utente;
import com.jetly.backend.model.Volo;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.JetRepository;
import com.jetly.backend.repository.UtenteRepository;
import com.jetly.backend.repository.VoloRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final VoloRepository voloRepository;
    private final JetRepository jetRepository;
    private final AeroportoRepository aeroportoRepository;
    private final UtenteRepository utenteRepository;
    private final UtilityService utilityService;

    @Autowired
    public CustomerServiceImpl(VoloRepository voloRepository, JetRepository jetRepository, 
                               AeroportoRepository aeroportoRepository, UtenteRepository utenteRepository,
                               UtilityService utilityService) {
        this.voloRepository = voloRepository;
        this.jetRepository = jetRepository;
        this.aeroportoRepository = aeroportoRepository;
        this.utenteRepository = utenteRepository;
        this.utilityService = utilityService;
    }

    @Override
    public void bookFlight(String jetId, String from, String to, LocalDateTime date, int passengers, String username) {
        if (date.isBefore(LocalDateTime.now())) {
            throw new BusinessLogicException("Non è possibile prenotare un volo nel passato.");
        }
        if (from.equalsIgnoreCase(to)) {
            throw new BusinessLogicException("L'aeroporto di partenza e arrivo non possono coincidere.");
        }

        Aeroporto partenza = aeroportoRepository.findById(from)
                .orElseThrow(() -> new BusinessLogicException("Aeroporto di partenza non trovato: " + from));
        Aeroporto arrivo = aeroportoRepository.findById(to)
                .orElseThrow(() -> new BusinessLogicException("Aeroporto di arrivo non trovato: " + to));

        double distance = utilityService.getAirportDistance(from, to);

        // Usiamo il jetId fornito dal frontend
        Jet selectedJet = jetRepository.findById(jetId)
                .orElseThrow(() -> new BusinessLogicException("Jet selezionato non trovato."));

        // Verifichiamo che il jet sia comunque adatto e disponibile
        if (selectedJet.getModello().getNumPasseggeri() < passengers) {
            throw new BusinessLogicException("Il jet selezionato non ha abbastanza posti.");
        }
        
        // Calcoliamo la distanza totale (repositioning + base distance) per l'autonomia
        // Nota: semplifichiamo riutilizzando la logica di autonomia minima per ora
        if (selectedJet.getModello().getAutonomia() < distance) {
            throw new BusinessLogicException("Il jet selezionato non ha autonomia sufficiente per questa tratta.");
        }

        if (!utilityService.getJetAvailability(selectedJet.getId(), date)) {
            throw new BusinessLogicException("Il jet selezionato non è disponibile per questa data/ora.");
        }

        Volo volo = new Volo();
        volo.setId("FL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        volo.setIATApartenza(partenza);
        volo.setIATAarrivo(arrivo);
        volo.setData(date);
        volo.setPosti(passengers);
        volo.setJet(selectedJet);
        
        if (username != null) {
            Utente u = utenteRepository.findById(username).orElse(null);
            volo.setUtente(u);
        }

        // Calcolo simulato del costo basato sulla distanza
        volo.setDurata(distance / 700.0);
        volo.setCosto(distance * 5.0); 
        
        voloRepository.save(volo);
    }

    @Override
    public List<FlightDto> getFlightList(String username) {
        List<Volo> flights;
        if (username != null) {
            Utente u = utenteRepository.findById(username).orElse(null);
            if (u != null) {
                flights = voloRepository.findByUtente(u);
            } else {
                flights = List.of();
            }
        } else {
            flights = voloRepository.findAll();
        }

        return flights.stream()
                .map(v -> new FlightDto(
                        v.getId(),
                        v.getIATApartenza() != null ? v.getIATApartenza().getCodiceIATA() : null,
                        v.getIATAarrivo() != null ? v.getIATAarrivo().getCodiceIATA() : null,
                        v.getData(),
                        v.getDurata(),
                        v.getCosto(),
                        v.getPosti(),
                        v.getJet() != null ? v.getJet().getId() : null
                ))
                .collect(Collectors.toList());
    }

    @Override
    public void editFlight(String id, FlightDto flightDto) {
        Volo volo = voloRepository.findById(id).orElse(null);
        if (volo != null) {
            // Mappiamo i campi del DTO all'entità (semplificazione)
            volo.setData(flightDto.data());
            volo.setDurata(flightDto.durata());
            volo.setCosto(flightDto.costo());
            volo.setPosti(flightDto.posti());
            voloRepository.save(volo);
        }
    }

    @Override
    public void cancelFlight(String id) {
        voloRepository.deleteById(id);
    }
}
