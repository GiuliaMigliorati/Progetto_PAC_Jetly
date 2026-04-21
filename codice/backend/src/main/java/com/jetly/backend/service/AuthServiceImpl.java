package com.jetly.backend.service;

import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.interfaces.AuthService;
import com.jetly.backend.model.Utente;
import com.jetly.backend.repository.UtenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jetly.backend.dto.LoginResponseDto;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthServiceImpl.class);
    private final UtenteRepository utenteRepository;

    @Autowired
    public AuthServiceImpl(final UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    @Override
    public void register(final String email, final String username, final String password, final boolean role, final String nome, final String cognome) {
        LOGGER.info("Attempting to register user: {}", username);
        
        if (utenteRepository.existsById(username)) {
            LOGGER.warn("Registration failed: Username {} already exists", username);
            throw new BusinessLogicException("Lo username '" + username + "' è già in uso.");
        }

        if (utenteRepository.findByMail(email).isPresent()) {
            LOGGER.warn("Registration failed: Email {} already exists", email);
            throw new BusinessLogicException("L'indirizzo email '" + email + "' è già associato a un account.");
        }

        try {
            final Utente utente = new Utente();
            utente.setId(username); // Usiamo username come ID
            utente.setMail(email);
            utente.setHash(password); // In un caso reale, qui andrebbe BCrypt
            utente.setTipo(role);
            utente.setNome(nome);
            utente.setCognome(cognome);
            utenteRepository.save(utente);
            LOGGER.info("User registered successfully: {}", username);
        } catch (Exception e) {
            LOGGER.error("Error during registration for user {}: {}", username, e.getMessage());
            throw e;
        }
    }

    @Override
    public LoginResponseDto signIn(final String username, final String password) {
        Optional<Utente> utenteOpt = utenteRepository.findById(username);
        
        // Se non trovato per ID, prova per email
        if (utenteOpt.isEmpty()) {
            utenteOpt = utenteRepository.findByMail(username);
        }

        if (utenteOpt.isEmpty()) {
            throw new BusinessLogicException("Utente non registrato");
        }

        if (!utenteOpt.get().getHash().equals(password)) {
            throw new BusinessLogicException("Password errata");
        }

        final Utente utente = utenteOpt.get();
        return new LoginResponseDto("mock-jwt-token-for-" + utente.getId(), utente.isTipo());
    }

    @Override
    public String refreshToken(final String token) {
        return token; // Mock
    }

    @Override
    public void logout(final String token) {
        // Mock
    }
}
