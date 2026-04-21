package com.jetly.backend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<String> handleBusinessLogic(final BusinessLogicException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<String> handleMissingParams(final MissingServletRequestParameterException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Parametro mancante: " + exception.getParameterName());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> handleValidationExceptions(final MethodArgumentNotValidException exception) {
        final StringBuilder builder = new StringBuilder("Dati non validi: ");
        exception.getBindingResult().getAllErrors().forEach(error -> {
            final String fieldName = (error instanceof FieldError fieldError) ? fieldError.getField() : error.getObjectName();
            final String message = error.getDefaultMessage();
            builder.append(fieldName).append(" (").append(message).append("), ");
        });
        String finalMessage = builder.toString();
        if (finalMessage.endsWith(", ")) {
            finalMessage = finalMessage.substring(0, finalMessage.length() - 2);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(finalMessage);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneral(final Exception exception) {
        LOGGER.error("Eccezione non gestita catturata da GlobalExceptionHandler: ", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Errore interno del server: " + exception.getMessage());
    }
}
