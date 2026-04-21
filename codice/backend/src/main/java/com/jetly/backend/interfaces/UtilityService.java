package com.jetly.backend.interfaces;

import com.jetly.backend.dto.OptimizationDto;
import com.jetly.backend.model.Aeroporto;

import java.time.LocalDateTime;
import java.util.List;

public interface UtilityService {
    double getAirportDistance(String from, String to);
    List<Aeroporto> getNearbyAirports(String airport);
    boolean getJetAvailability(String jet, LocalDateTime date);
    OptimizationDto optimize(String from, String to, LocalDateTime date, int maxPotentialDemand);
    List<OptimizationDto> search(String from, String to, LocalDateTime date, int maxPotentialDemand);
}
