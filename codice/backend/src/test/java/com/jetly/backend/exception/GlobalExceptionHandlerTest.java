package com.jetly.backend.exception;

import com.jetly.backend.controller.UtilityController;
import com.jetly.backend.interfaces.UtilityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UtilityController.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UtilityService utilityService;

    @Test
    void testHandleBusinessLogic() throws Exception {
        when(utilityService.getAirportDistance(anyString(), anyString()))
                .thenThrow(new BusinessLogicException("Errore di business"));

        mockMvc.perform(get("/api/utility/distance")
                .param("from", "FCO")
                .param("to", "LIN"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Errore di business"));
    }

    @Test
    void testHandleGeneralException() throws Exception {
        when(utilityService.getAirportDistance(anyString(), anyString()))
                .thenThrow(new RuntimeException("Errore generico"));

        mockMvc.perform(get("/api/utility/distance")
                .param("from", "FCO")
                .param("to", "LIN"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Errore interno del server: Errore generico"));
    }

    @Test
    void testHandleMissingParams() throws Exception {
        mockMvc.perform(get("/api/utility/distance")
                .param("to", "LIN")) // 'from' mancante
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Parametro mancante: from"));
    }

    @Test
    void testHandleValidationExceptions() throws Exception {
        // Usiamo un endpoint che ha @Valid (es: /api/utility/optimize)
        // Passando un oggetto non valido (es: passengers < 1)
        String invalidRequest = "{\"from\":\"FCO\", \"to\":\"LIN\", \"date\":\"2026-03-31T12:00:00\", \"passengers\":0}";

        mockMvc.perform(post("/api/utility/optimize")
                .contentType("application/json")
                .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Dati non validi")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("passengers")));
    }
}
