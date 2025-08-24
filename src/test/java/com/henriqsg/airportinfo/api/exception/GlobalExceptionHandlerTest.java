package com.henriqsg.airportinfo.api.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.net.URI;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private ServerWebExchange exchange;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        exchange = createMockExchange("/airports");
    }

    @Test
    void handleResponseStatusException_shouldReturnNotFound() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.NOT_FOUND, "Endpoint not found");
        ServerWebExchange exchangeWithMethod = createMockExchange("/airports", true);

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleResponseStatusException(exception, exchangeWithMethod);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("Not Found");
                assertThat(response.getBody().getStatus()).isEqualTo(404);
                assertThat(response.getBody().getDetail()).isEqualTo("Endpoint not found");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("method");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
            })
            .verifyComplete();
    }

    @Test
    void handleServerWebInputException_shouldReturnBadRequest() {
        // Given
        ServerWebInputException exception = new ServerWebInputException("Required request parameter 'icao' is not present");

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleServerWebInputException(exception, exchange);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("Invalid Request Input");
                assertThat(response.getBody().getStatus()).isEqualTo(400);
                assertThat(response.getBody().getDetail()).contains("Required request parameter 'icao' is not present");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
            })
            .verifyComplete();
    }

    @Test
    void handleConstraintViolationException_shouldReturnBadRequest() {
        // Given
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(mock(jakarta.validation.Path.class));
        when(violation.getPropertyPath().toString()).thenReturn("byIcaos.icaos");
        when(violation.getInvalidValue()).thenReturn("ABC");
        when(violation.getMessage()).thenReturn("must match \"[A-Z]{3,4}\"");

        ConstraintViolationException exception = new ConstraintViolationException(Set.of(violation));

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleConstraintViolationException(exception, exchange);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("Validation Failed");
                assertThat(response.getBody().getStatus()).isEqualTo(400);
                assertThat(response.getBody().getDetail()).isEqualTo("One or more request parameters failed validation");
                assertThat(response.getBody().getProperties()).containsKey("violations");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
                
                @SuppressWarnings("unchecked")
                List<Object> violations = (List<Object>) response.getBody().getProperties().get("violations");
                assertThat(violations).hasSize(1);
            })
            .verifyComplete();
    }

    @Test
    void handleWebClientResponseException_shouldReturnUpstreamStatus() {
        // Given
        WebClientResponseException exception = WebClientResponseException.create(
                404, "Not Found", null, "Airport not found".getBytes(), null);

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleWebClientResponseException(exception, exchange);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("External Service Error");
                assertThat(response.getBody().getStatus()).isEqualTo(404);
                assertThat(response.getBody().getDetail()).contains("Airport not found");
                assertThat(response.getBody().getProperties()).containsKey("upstreamStatus");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
                assertThat(response.getBody().getProperties().get("upstreamStatus")).isEqualTo(404);
            })
            .verifyComplete();
    }

    @Test
    void handleWebClientRequestException_shouldReturnServiceUnavailable() {
        // Given
        WebClientRequestException exception = new WebClientRequestException(
                new RuntimeException("Connection timeout"), 
                HttpMethod.GET, 
                URI.create("http://example.com"), 
                HttpHeaders.EMPTY);

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleWebClientRequestException(exception, exchange);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("External Service Unavailable");
                assertThat(response.getBody().getStatus()).isEqualTo(503);
                assertThat(response.getBody().getDetail()).contains("Failed to connect to external service");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
            })
            .verifyComplete();
    }

    @Test
    void handleGenericException_shouldReturnInternalServerError() {
        // Given
        RuntimeException exception = new RuntimeException("Unexpected error");

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleGenericException(exception, exchange);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("Internal Server Error");
                assertThat(response.getBody().getStatus()).isEqualTo(500);
                assertThat(response.getBody().getDetail()).isEqualTo("An unexpected error occurred while processing your request");
                assertThat(response.getBody().getProperties()).containsKey("path");
                assertThat(response.getBody().getProperties()).containsKey("timestamp");
            })
            .verifyComplete();
    }

    @Test
    void handleGenericException_shouldDelegateResponseStatusException() {
        // Given
        ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid request");
        ServerWebExchange exchangeWithMethod = createMockExchange("/airports", true);

        // When
        Mono<ResponseEntity<ProblemDetail>> result = exceptionHandler.handleGenericException(exception, exchangeWithMethod);

        // Then
        StepVerifier.create(result)
            .assertNext(response -> {
                assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                assertThat(response.getBody()).isNotNull();
                assertThat(response.getBody().getTitle()).isEqualTo("Bad Request");
                assertThat(response.getBody().getStatus()).isEqualTo(400);
                assertThat(response.getBody().getDetail()).isEqualTo("Invalid request");
            })
            .verifyComplete();
    }

    private ServerWebExchange createMockExchange(String path) {
        return createMockExchange(path, false);
    }

    private ServerWebExchange createMockExchange(String path, boolean includeMethod) {
        ServerWebExchange exchange = mock(ServerWebExchange.class, RETURNS_DEEP_STUBS);
        
        // Use lenient() to avoid unnecessary stubbing warnings
        lenient().when(exchange.getRequest().getPath().value()).thenReturn(path);
        
        if (includeMethod) {
            lenient().when(exchange.getRequest().getMethod()).thenReturn(HttpMethod.GET);
        }

        return exchange;
    }
}