package com.jetly.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record BookingRequestDto(
    @JsonProperty("jetId")
    String jetId,

    @JsonProperty("from")
    @NotBlank(message = "L'aeroporto di partenza è obbligatorio")
    String from, 
    
    @JsonProperty("to")
    @NotBlank(message = "L'aeroporto di arrivo è obbligatorio")
    String to, 
    
    @JsonProperty("date")
    @NotNull(message = "La data del volo è obbligatoria")
    LocalDateTime date, 
    
    @JsonProperty("passengers")
    @Positive(message = "Il numero di passeggeri deve essere positivo")
    int passengers,
    
    @JsonProperty("username")
    String username
) { }
