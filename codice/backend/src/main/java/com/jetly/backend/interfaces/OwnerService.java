package com.jetly.backend.interfaces;

import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.dto.JetDetailsDto;
import com.jetly.backend.dto.JetDto;

import java.util.List;

public interface OwnerService {
    List<JetDto> getJetList();
    List<FlightDto> getFlightList();
    void addJet(JetDto jetDto);
    void removeJet(String id);
    void toggleStandBy(String id);
    JetDetailsDto getJetDetails(String id);
    com.jetly.backend.dto.OwnerDashboardDto getDashboardStats(String username);
    List<String> getJetModels();
}
