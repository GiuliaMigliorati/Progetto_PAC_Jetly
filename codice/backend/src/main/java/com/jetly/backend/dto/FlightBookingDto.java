package com.jetly.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record FlightBookingDto(
    @NotBlank String jetId,
    @NotBlank String fromIATA,
    @NotBlank String toIATA,
    @NotNull LocalDateTime date,
    @Positive int passengers,
    @Positive double cost,
    @NotBlank String username // L'utente che prenota
) {}
