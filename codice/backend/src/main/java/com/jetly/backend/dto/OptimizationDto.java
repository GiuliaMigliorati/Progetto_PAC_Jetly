package com.jetly.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Positive;

public record OptimizationDto(
    @JsonProperty("jetId")
    String jetId,
    @JsonProperty("modelName")
    String modelName,
    @JsonProperty("price")
    @Positive(message = "Il prezzo deve essere positivo")
    double price,
    @JsonProperty("passengers")
    @Positive(message = "Il numero di passeggeri deve essere positivo")
    int passengers,
    @JsonProperty("profit")
    double profit,
    @JsonProperty("cost")
    @Positive(message = "Il costo deve essere positivo")
    double cost,
    @JsonProperty("duration")
    @Positive(message = "La durata deve essere positiva")
    double duration,
    @JsonProperty("score")
    double score
) { }
