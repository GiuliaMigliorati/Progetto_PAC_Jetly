package com.jetly.backend.controller;

import com.jetly.backend.dto.LoginDto;
import com.jetly.backend.dto.LoginResponseDto;
import com.jetly.backend.dto.RegisterDto;
import com.jetly.backend.interfaces.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signin")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginDto loginDto) {
        return ResponseEntity.ok(authService.signIn(loginDto.username(), loginDto.password()));
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterDto registerDto) {
        authService.register(
            registerDto.email(),
            registerDto.username(),
            registerDto.password(),
            registerDto.role(),
            registerDto.nome(),
            registerDto.cognome()
        );
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ResponseEntity.ok(Map.of("message", "Logout effettuato"));
    }
}
