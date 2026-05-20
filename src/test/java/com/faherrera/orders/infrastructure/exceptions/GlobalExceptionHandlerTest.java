package com.faherrera.orders.infrastructure.exceptions;

import com.faherrera.orders.domain.exception.DomainException;
import com.faherrera.orders.domain.exception.ErrorCode;
import com.faherrera.orders.infrastructure.in.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private GlobalExceptionHandler exceptionHandler;

    @Test
    void givenDomainException_whenHandle_thenReturnErrorResponse() {
        ErrorCode errorCode = ErrorCode.EMAIL_ALREADY_REGISTERED;
        DomainException ex = new DomainException(errorCode, "The email is already in use");

        when(request.getRequestURI()).thenReturn("/orders");

        ResponseEntity<ErrorResponse> response = exceptionHandler.handlerDomainException(ex, request);

        assertEquals(errorCode.getStatus(), response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("EMAIL_ALREADY_REGISTERED", response.getBody().getError());
        assertEquals("The email is already in use", response.getBody().getMessage());
        assertEquals("/orders", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    void givenMethodArgumentNotValidException_whenHandle_thenReturnFieldErrors() {
        // --- ARRANGE ---
        // 1. Mockeamos el BindingResult (que es donde Spring guarda los errores de validación)
        BindingResult bindingResult = mock(BindingResult.class);

        // 2. Creamos un error ficticio simulando que falló el campo "email"
        FieldError fieldError = new FieldError("orderRequest", "email", "The email is necessary");
        when(bindingResult.getAllErrors()).thenReturn(List.of(fieldError));

        // 3. Creamos la excepción inyectando nuestro BindingResult falseado
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        // --- ACT ---
        ResponseEntity<Map<String, String>> response = exceptionHandler.handleValidationExceptions(ex);

        // --- ASSERT ---
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals("The email is necessary", response.getBody().get("email"));
    }

    @Test
    void givenGenericDataIntegrityViolation_whenHandle_thenReturnGenericConflict() {
        // --- ARRANGE ---
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Generic DB error");
        when(request.getRequestURI()).thenReturn("/orders");

        // --- ACT ---
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDatabaseExceptions(ex, request);

        // --- ASSERT ---
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICT", response.getBody().getError());
        assertEquals("Conflict in database. The register already exists.", response.getBody().getMessage());
    }

    @Test
    void givenDuplicateKeyDataIntegrityViolation_whenHandle_thenReturnSpecificConflict() {
        // --- ARRANGE ---
        // Para entrar al 'if' anidado, necesitamos construir la cadena de causas de la excepción
        Throwable rootCause = new Throwable("ERROR: duplicate key value violates unique constraint 'orders_email_key'");
        Throwable middleCause = new Throwable("Wrapper exception", rootCause);
        DataIntegrityViolationException ex = new DataIntegrityViolationException("Data integrity violation", middleCause);

        when(request.getRequestURI()).thenReturn("/orders");

        // --- ACT ---
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDatabaseExceptions(ex, request);

        // --- ASSERT ---
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("CONFLICT", response.getBody().getError());
        // Verificamos que efectivamente detectó el "duplicate key value" y cambió el mensaje
        assertEquals("Email already registered.", response.getBody().getMessage());
    }
}