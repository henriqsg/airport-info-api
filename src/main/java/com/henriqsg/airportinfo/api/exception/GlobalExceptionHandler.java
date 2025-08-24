package com.henriqsg.airportinfo.api.exception;

import java.time.OffsetDateTime;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;


/**
 * Global exception handler that provides standardized RFC 7807 Problem Detail responses.
 * Uses Spring's built-in ProblemDetail instead of external libraries.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles ResponseStatusException (including 404 for unmapped paths).
     * Preserves the original status code and adds contextual information.
     */
    @ExceptionHandler(ResponseStatusException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleResponseStatusException(
            ResponseStatusException ex, ServerWebExchange exchange) {
        
        log.warn("ResponseStatusException {} on path '{}': {}", 
                ex.getStatusCode(), exchange.getRequest().getPath(), ex.getReason());
        
        ProblemDetail pd = ex.getBody();
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("method", exchange.getRequest().getMethod().name());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(pd));
    }

    /**
     * Handles WebClient response exceptions (4xx/5xx from external services).
     * Preserves the upstream status code and response details.
     */
    @ExceptionHandler(WebClientResponseException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleWebClientResponseException(
            WebClientResponseException ex, ServerWebExchange exchange) {
        
        log.error("WebClient response error {} for path '{}': {}", 
                ex.getStatusCode(), exchange.getRequest().getPath(), ex.getMessage());
        
        ProblemDetail pd = ProblemDetail.forStatus(ex.getStatusCode());
        pd.setTitle("External Service Error");
        pd.setDetail("Upstream service returned: " + ex.getResponseBodyAsString());
        pd.setProperty("upstreamStatus", ex.getStatusCode().value());
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.status(ex.getStatusCode()).body(pd));
    }

    /**
     * Handles WebClient request exceptions (network/IO timeouts, DNS, connection errors).
     * Returns 503 Service Unavailable for upstream connectivity issues.
     */
    @ExceptionHandler(WebClientRequestException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleWebClientRequestException(
            WebClientRequestException ex, ServerWebExchange exchange) {
        
        log.error("WebClient request error for path '{}': {}", 
                exchange.getRequest().getPath(), ex.getMessage());
        
        ProblemDetail pd = ProblemDetail.forStatus(503);
        pd.setTitle("External Service Unavailable");
        pd.setDetail("Failed to connect to external service: " + ex.getMessage());
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.status(503).body(pd));
    }

    /**
     * Handles server web input exceptions (query param/body binding issues).
     * Returns 400 Bad Request for invalid input data.
     */
    @ExceptionHandler(ServerWebInputException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleServerWebInputException(
            ServerWebInputException ex, ServerWebExchange exchange) {
        
        log.warn("Server web input error on path '{}': {}", 
                exchange.getRequest().getPath(), ex.getReason());
        
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Invalid Request Input");
        pd.setDetail(ex.getReason());
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.badRequest().body(pd));
    }

    /**
     * Handles constraint validation exceptions (@Pattern, @NotNull, etc.).
     * Returns 400 Bad Request with detailed validation error information.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public Mono<ResponseEntity<ProblemDetail>> handleConstraintViolationException(
            ConstraintViolationException ex, ServerWebExchange exchange) {
        
        log.warn("Constraint validation error on path '{}': {}", 
                exchange.getRequest().getPath(), ex.getMessage());
        
        ProblemDetail pd = ProblemDetail.forStatus(400);
        pd.setTitle("Validation Failed");
        pd.setDetail("One or more request parameters failed validation");
        pd.setProperty("violations", ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        "parameter", v.getPropertyPath().toString(),
                        "invalidValue", String.valueOf(v.getInvalidValue()),
                        "message", v.getMessage()
                ))
                .toList());
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.badRequest().body(pd));
    }

    /**
     * Handles any unexpected exceptions that aren't caught by more specific handlers.
     * Returns 500 Internal Server Error with minimal details to avoid information leakage.
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<ProblemDetail>> handleGenericException(
            Exception ex, ServerWebExchange exchange) {
        
        // Let more specific handlers deal with ResponseStatusException
        if (ex instanceof ResponseStatusException rse) {
            return handleResponseStatusException(rse, exchange);
        }
        
        log.error("Unexpected error on path '{}': {}", 
                exchange.getRequest().getPath(), ex.getMessage(), ex);
        
        ProblemDetail pd = ProblemDetail.forStatus(500);
        pd.setTitle("Internal Server Error");
        pd.setDetail("An unexpected error occurred while processing your request");
        pd.setProperty("path", exchange.getRequest().getPath().value());
        pd.setProperty("timestamp", OffsetDateTime.now().toString());
        
        return Mono.just(ResponseEntity.status(500).body(pd));
    }
}
