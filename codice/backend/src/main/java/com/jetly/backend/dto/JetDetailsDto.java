package com.jetly.backend.dto;

import java.util.List;

public record JetDetailsDto(
    String id,
    String nomeModello,
    int numPasseggeri,
    String baseAirport,
    double pilotSalary,
    List<FlightDto> upcomingFlights
) {}
