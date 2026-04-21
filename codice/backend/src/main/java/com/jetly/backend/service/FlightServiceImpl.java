package com.jetly.backend.service;

import com.jetly.backend.dto.AirportDto;
import com.jetly.backend.interfaces.FlightService;
import com.jetly.backend.model.Citta;
import com.jetly.backend.repository.AeroportoRepository;
import com.jetly.backend.repository.CittaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class FlightServiceImpl implements FlightService {

    private final AeroportoRepository airportRepo;
    private final CittaRepository cittaRepo;

    @Autowired
    public FlightServiceImpl(final AeroportoRepository airportRepo, final CittaRepository cittaRepo) {
        this.airportRepo = airportRepo;
        this.cittaRepo = cittaRepo;
    }

    @Override
    public List<String> getAvailableCities() {
        return cittaRepo.findAll().stream()
                .map(Citta::getNome)
                .collect(Collectors.toList());
    }

    @Override
    public boolean getAirportAvailability(final String iataCode, final LocalDateTime date) {
        // Mock: Assumiamo che gli aeroporti siano sempre disponibili
        return airportRepo.existsById(iataCode);
    }

    @Override
    public List<AirportDto> getAvailableAirports(final String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return airportRepo.findAll().stream()
                    .map(a -> new AirportDto(a.getCodiceIATA(), a.getNome(), a.getCitta().getNome()))
                    .collect(Collectors.toList());
        }
        return airportRepo.findByCittaNomeIgnoreCase(cityName).stream()
                .map(a -> new AirportDto(a.getCodiceIATA(), a.getNome(), a.getCitta().getNome()))
                .collect(Collectors.toList());
    }
}
