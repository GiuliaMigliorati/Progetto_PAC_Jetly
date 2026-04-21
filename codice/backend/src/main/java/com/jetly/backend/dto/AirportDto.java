package com.jetly.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AirportDto(
    @NotBlank(message = "Il codice IATA è obbligatorio")
    @Size(min = 3, max = 3, message = "Il codice IATA deve essere di 3 caratteri")
    String codiceIATA, 
    @NotBlank(message = "Il nome dell'aeroporto è obbligatorio")
    String nome, 
    @NotBlank(message = "Il nome della città è obbligatorio")
    String nomeCitta
) { }
