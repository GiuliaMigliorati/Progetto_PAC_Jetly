package com.jetly.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jetly.backend.dto.LoginDto;
import com.jetly.backend.dto.LoginResponseDto;
import com.jetly.backend.dto.RegisterDto;
import com.jetly.backend.interfaces.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testRegister_Success() throws Exception {
        RegisterDto dto = new RegisterDto("test@example.com", "user1", "Nome", "Cognome", "pass123", false);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk());

        verify(authService).register(eq("test@example.com"), eq("user1"), eq("pass123"), eq(false), eq("Nome"), eq("Cognome"));
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginDto dto = new LoginDto("user1", "pass123");
        LoginResponseDto responseDto = new LoginResponseDto("mock-token", false);
        when(authService.signIn("user1", "pass123")).thenReturn(responseDto);

        mockMvc.perform(post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("mock-token"))
                .andExpect(jsonPath("$.role").value(false));
    }

    @Test
    void testLogin_UserNotFound() throws Exception {
        LoginDto dto = new LoginDto("nonexistent", "pass123");
        when(authService.signIn("nonexistent", "pass123"))
                .thenThrow(new com.jetly.backend.exception.BusinessLogicException("Utente non registrato"));

        mockMvc.perform(post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Utente non registrato"));
    }

    @Test
    void testLogin_WrongPassword() throws Exception {
        LoginDto dto = new LoginDto("user1", "wrongpass");
        when(authService.signIn("user1", "wrongpass"))
                .thenThrow(new com.jetly.backend.exception.BusinessLogicException("Password errata"));

        mockMvc.perform(post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Password errata"));
    }

    @Test
    void testLogout() throws Exception {
        mockMvc.perform(post("/api/auth/logout")
                .header("Authorization", "mock-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logout effettuato"));

        verify(authService).logout("mock-token");
    }
}
