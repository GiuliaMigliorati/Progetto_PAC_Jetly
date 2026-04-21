package com.jetly.backend.dto;

import java.util.List;

public record OwnerDashboardDto(
    double monthlyEarnings,
    int completedFlights,
    double flightHours,
    int newCustomers,
    List<JetDto> jets,
    List<ActivityDto> recentActivities
) {}
