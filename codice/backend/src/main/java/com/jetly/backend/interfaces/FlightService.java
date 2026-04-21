package com.jetly.backend.interfaces;

import com.jetly.backend.dto.AirportDto;

import java.time.LocalDateTime;
import java.util.List;

public interface FlightService {
    List<String> getAvailableCities();
    boolean getAirportAvailability(String iataCode, LocalDateTime date);
    List<AirportDto> getAvailableAirports(String city);
}
