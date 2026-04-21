package com.jetly.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record JetDto(
    @NotBlank(message = "L'ID del jet è obbligatorio")
    String id, 
    @NotBlank(message = "Il nome del modello è obbligatorio")
    String nomeModello, 
    @Positive(message = "Il numero di passeggeri deve essere positivo")
    int numPasseggeri, 
    @NotBlank(message = "L'aeroporto base è obbligatorio")
    String aeroportoBaseIATA,
    String username,
    String status
) { }
