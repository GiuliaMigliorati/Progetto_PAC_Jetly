package com.jetly.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDto(
    @NotBlank(message = "L'email è obbligatoria")
    @Email(message = "Formato email non valido")
    String email,
    @NotBlank(message = "Lo username è obbligatorio")
    @Size(min = 4, message = "Lo username deve avere almeno 4 caratteri")
    String username,
    @NotBlank(message = "Il nome è obbligatorio")
    String nome,
    @NotBlank(message = "Il cognome è obbligatorio")
    String cognome,
    @NotBlank(message = "La password è obbligatoria")
    @Size(min = 6, message = "La password deve avere almeno 6 caratteri")
    String password,
    boolean role // role is a primitive boolean, no @NotBlank needed
) { }

