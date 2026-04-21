package com.jetly.backend.service;

import com.jetly.backend.exception.BusinessLogicException;
import com.jetly.backend.model.Utente;
import com.jetly.backend.repository.UtenteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.jetly.backend.dto.LoginResponseDto;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UtenteRepository utenteRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_Success() {
        when(utenteRepository.existsById("newuser")).thenReturn(false);

        authService.register("test@example.com", "newuser", "password123", true, "Mario", "Rossi");

        ArgumentCaptor<Utente> captor = ArgumentCaptor.forClass(Utente.class);
        verify(utenteRepository, times(1)).save(captor.capture());
        
        Utente saved = captor.getValue();
        assertEquals("newuser", saved.getId());
        assertEquals("test@example.com", saved.getMail());
        assertEquals("password123", saved.getHash());
        assertTrue(saved.isTipo());
        assertEquals("Mario", saved.getNome());
        assertEquals("Rossi", saved.getCognome());
    }

    @Test
    void testRegister_AlreadyExists_ThrowsException() {
        when(utenteRepository.existsById("existinguser")).thenReturn(true);

        assertThrows(BusinessLogicException.class, () -> 
            authService.register("test@example.com", "existinguser", "password123", false, "Nome", "Cognome")
        );

        verify(utenteRepository, never()).save(any(Utente.class));
    }

    @Test
    void testSignIn_Success() {
        Utente utente = new Utente();
        utente.setId("user1");
        utente.setHash("secret");
        utente.setTipo(true); // Owner
        
        when(utenteRepository.findById("user1")).thenReturn(Optional.of(utente));

        LoginResponseDto response = authService.signIn("user1", "secret");

        assertNotNull(response);
        assertEquals("mock-jwt-token-for-user1", response.getToken());
        assertTrue(response.isRole());
    }

    @Test
    void testSignIn_WrongPassword_ThrowsException() {
        Utente utente = new Utente();
        utente.setId("user1");
        utente.setHash("secret");
        
        when(utenteRepository.findById("user1")).thenReturn(Optional.of(utente));

        assertThrows(BusinessLogicException.class, () -> 
            authService.signIn("user1", "wrongpass")
        );
    }

    @Test
    void testSignIn_UserNotFound_ThrowsException() {
        when(utenteRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(BusinessLogicException.class, () -> 
            authService.signIn("unknown", "anypass")
        );
    }

    @Test
    void testRefreshToken() {
        String token = authService.refreshToken("old-token");
        assertEquals("old-token", token);
    }

    @Test
    void testLogout() {
        authService.logout("token");
    }
}
