
package com.example.task_management.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();

        request = new MockHttpServletRequest();
        request.setRequestURI("/api/users");
    }

    @Test
    void shouldHandleNotFoundException() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("User not found");

        var response = handler.handleNotFound(exception, request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("User not found", response.getBody().get("message"));
        assertEquals("/api/users", response.getBody().get("path"));
    }

    @Test
    void shouldHandleDuplicateResourceException() {
        DuplicateResourceException exception =
                new DuplicateResourceException("Email already exists");

        var response = handler.handleConflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Email already exists", response.getBody().get("message"));
    }

    @Test
    void shouldHandleResourceConflictException() {
        ResourceConflictException exception =
                new ResourceConflictException("User has existing tasks");

        var response = handler.handleConflict(exception, request);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("User has existing tasks", response.getBody().get("message"));
    }

    @Test
    void shouldHandleInvalidIdempotencyKey() {
        var response = handler.handleInvalidIdempotencyKey(
                new InvalidIdempotencyKeyException("Idempotency-Key is required"), request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Idempotency-Key is required", response.getBody().get("message"));
    }

    @Test
    void shouldHandleValidationException() throws Exception {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new Object(), "request");

        bindingResult.addError(
                new FieldError(
                        "request",
                        "name",
                        "Name is required"
                )
        );

        MethodParameter parameter =
                new MethodParameter(
                        GlobalExceptionHandlerTest.class
                                .getDeclaredMethod("dummyMethod", String.class),
                        0
                );

        MethodArgumentNotValidException exception =
                new MethodArgumentNotValidException(parameter, bindingResult);

        var response = handler.handleValidation(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "name: Name is required",
                response.getBody().get("message")
        );
    }


    @Test
    void testHandleInvalidBody() {

        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setRequestURI("/api/tasks");

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid JSON",
                        new MockHttpInputMessage("{}".getBytes())
                );

        ResponseEntity<Map<String, Object>> response =
                handler.handleInvalidBody(exception, request);

        assertEquals(400, response.getStatusCode().value());

        assertEquals(
                "Invalid request body or enum value.",
                response.getBody().get("message")
        );

        assertEquals(
                "/api/tasks",
                response.getBody().get("path")
        );
    }

    private void dummyMethod(String value) {
        // Used to create MethodParameter for the validation test.
    }


    @Test
    void shouldHandleTypeMismatch() {
        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException(
                        "abc",
                        Integer.class,
                        "id",
                        null,
                        null
                );

        var response = handler.handleTypeMismatch(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid value for parameter: id",
                response.getBody().get("message")
        );
    }

    @Test
    void shouldHandleUnexpectedException() {
        Exception exception = new Exception("Internal error");

        var response = handler.handleUnexpected(exception, request);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        assertEquals(
                "An unexpected error occurred.",
                response.getBody().get("message")
        );
    }
}
