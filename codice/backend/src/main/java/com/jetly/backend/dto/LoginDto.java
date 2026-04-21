package com.jetly.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDto(
    @NotBlank(message = "Lo username è obbligatorio")
    String username,
    @NotBlank(message = "La password è obbligatoria")
    String password
) { }
