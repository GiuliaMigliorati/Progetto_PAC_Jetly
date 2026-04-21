package com.jetly.backend.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record FlightDto(
    String id, 
    @NotBlank(message = "L'aeroporto di partenza è obbligatorio")
    String partenzaIATA, 
    @NotBlank(message = "L'aeroporto di arrivo è obbligatorio")
    String arrivoIATA, 
    @Future(message = "La data del volo deve essere nel futuro")
    LocalDateTime data, 
    @Positive(message = "La durata deve essere positiva")
    double durata, 
    @Positive(message = "Il costo deve essere positivo")
    double costo, 
    @Positive(message = "Il numero di posti deve essere positivo")
    int posti, 
    @NotBlank(message = "Il Jet ID è obbligatorio")
    String jetId
) { }
