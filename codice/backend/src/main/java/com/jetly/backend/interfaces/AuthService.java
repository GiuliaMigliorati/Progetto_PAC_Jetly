package com.jetly.backend.interfaces;

import com.jetly.backend.dto.LoginResponseDto;

public interface AuthService {
    void register(String email, String username, String password, boolean role, String nome, String cognome);
    LoginResponseDto signIn(String username, String password);
    String refreshToken(String token);
    void logout(String token);
}
