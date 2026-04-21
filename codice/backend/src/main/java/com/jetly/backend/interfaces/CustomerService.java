package com.jetly.backend.interfaces;

import com.jetly.backend.dto.FlightDto;

import java.time.LocalDateTime;
import java.util.List;

public interface CustomerService {
    void bookFlight(String jetId, String from, String to, LocalDateTime date, int passengers, String username);
    List<FlightDto> getFlightList(String username);
    void editFlight(String id, FlightDto flightDto);
    void cancelFlight(String id);
}
