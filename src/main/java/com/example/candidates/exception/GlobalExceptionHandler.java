package com.example.candidates.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CandidateNotFoundException.class)
    public ResponseEntity<ApiError> notFound(CandidateNotFoundException ex, HttpServletRequest request) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiError> duplicate(DuplicateEmailException ex, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    // Database constraint also protects against concurrent requests passing the email pre-check.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> conflict(DataIntegrityViolationException ex, HttpServletRequest request) {
        return error(HttpStatus.CONFLICT, "Candidate conflicts with an existing record or data constraint.",
                request.getRequestURI(), Map.of());
    }

    @ExceptionHandler(InvalidFilterException.class)
    public ResponseEntity<ApiError> invalidFilter(InvalidFilterException ex, HttpServletRequest request) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), Map.of());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, org.springframework.web.context.request.WebRequest request) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (FieldError field : ex.getBindingResult().getFieldErrors()) {
            fields.putIfAbsent(field.getField(), field.getDefaultMessage());
        }
        return frameworkError(status, "Request validation failed.", request, fields, headers);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(Exception ex, HttpServletRequest request) {
        // Avoid including exception text/SQL values that may contain candidate PII in logs.
        log.error("Unexpected candidate request failure: {}", ex.getClass().getSimpleName());
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.",
                request.getRequestURI(), Map.of());
    }

    private ResponseEntity<ApiError> error(HttpStatus status, String message, String path, Map<String, String> fields) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), message, path, fields));
    }

    private ResponseEntity<Object> frameworkError(HttpStatusCode status, String message,
            org.springframework.web.context.request.WebRequest request, Map<String, String> fields, HttpHeaders headers) {
        String path = request instanceof org.springframework.web.context.request.ServletWebRequest servletRequest
                ? servletRequest.getRequest().getRequestURI() : "";
        return ResponseEntity.status(status).headers(headers)
                .body(new ApiError(Instant.now(), status.value(), message, path, fields));
    }
}
