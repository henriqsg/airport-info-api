package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import com.github.benmanes.caffeine.cache.Cache;
import com.henriqsg.airportinfo.TestDataFactory;
import com.henriqsg.airportinfo.domain.model.Airport;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class AviationProviderTest {

    @Mock
    private WebClient webClient;
    @Mock
    private Cache<String, Map<String, List<Airport>>> aviationCache;
    @Mock
    private CircuitBreaker aviationCb;
    @Mock
    private TimeLimiter aviationTimeLimiter;
    @Mock
    private Retry aviationRetry;

    private AviationProvider aviationProvider;

    @BeforeEach
    void setUp() {
        aviationProvider = new AviationProvider(
            webClient, 
            aviationTimeLimiter, 
            aviationRetry, 
            aviationCb, 
            aviationCache
        );
    }

    @Test
    void getAirportsByIcao_shouldReturnCachedResult_whenCacheHit() {
        // Given
        Set<String> icaos = Set.of("KCLT", "KAVL");
        String cacheKey = "KAVL,KCLT";
        Map<String, List<Airport>> cachedAirports = Map.of(
            "KCLT", List.of(TestDataFactory.createAirport1()),
            "KAVL", List.of(TestDataFactory.createAirport2())
        );
        
        when(aviationCache.getIfPresent(cacheKey)).thenReturn(cachedAirports);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(cachedAirports)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(cacheKey);
        verify(webClient, never()).get();
    }

    @Test
    void getAirportsByIcao_shouldReturnEmptyMap_whenCacheHitEmpty() {
        // Given
        Set<String> icaos = Set.of("KCLT");
        String cacheKey = "KCLT";
        Map<String, List<Airport>> emptyResult = Map.of();
        
        when(aviationCache.getIfPresent(cacheKey)).thenReturn(emptyResult);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(emptyResult)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(cacheKey);
        verify(webClient, never()).get();
    }

    @Test
    void getAirportsByIcao_shouldVerifyCorrectCacheKeyGeneration() {
        // Given
        Set<String> icaos = Set.of("zccc", "AAAA", "mmmm", "BBBB");
        String expectedCacheKey = "AAAA,BBBB,MMMM,ZCCC";
        Map<String, List<Airport>> cachedResult = Map.of();
        
        when(aviationCache.getIfPresent(expectedCacheKey)).thenReturn(cachedResult);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(cachedResult)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(expectedCacheKey);
    }

    @Test
    void getAirportsByIcao_shouldHandleEmptyIcaoList() {
        // Given
        Set<String> icaos = Set.of();
        String expectedCacheKey = "";
        Map<String, List<Airport>> cachedResult = Map.of();
        
        when(aviationCache.getIfPresent(expectedCacheKey)).thenReturn(cachedResult);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(cachedResult)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(expectedCacheKey);
    }

    @Test
    void getAirportsByIcao_shouldHandleSingleIcao() {
        // Given
        Set<String> icaos = Set.of("KCLT");
        String expectedCacheKey = "KCLT";
        Map<String, List<Airport>> cachedResult = Map.of(
            "KCLT", List.of(TestDataFactory.createTestAirport())
        );
        
        when(aviationCache.getIfPresent(expectedCacheKey)).thenReturn(cachedResult);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(cachedResult)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(expectedCacheKey);
    }

    @Test
    void getAirportsByIcao_shouldHandleMixedCaseIcaos() {
        // Given
        Set<String> icaos = Set.of("kclt", "KAVL", "klax");
        String expectedCacheKey = "KAVL,KCLT,KLAX";
        Map<String, List<Airport>> cachedResult = Map.of();
        
        when(aviationCache.getIfPresent(expectedCacheKey)).thenReturn(cachedResult);

        // When
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);

        // Then
        StepVerifier.create(result)
            .expectNext(cachedResult)
            .verifyComplete();
        
        verify(aviationCache).getIfPresent(expectedCacheKey);
    }

    @Test
    void getAirportsByIcao_shouldVerifyComponentsAreInjected() {
        // Given & When & Then
        assertThat(aviationProvider).isNotNull();
        
        // Test that calling the method doesn't throw NPE due to uninjected dependencies
        Set<String> icaos = Set.of("KCLT");
        when(aviationCache.getIfPresent(anyString())).thenReturn(Map.of());
        
        Mono<Map<String, List<Airport>>> result = aviationProvider.getAirportsByIcao(icaos);
        
        assertThat(result).isNotNull();
        StepVerifier.create(result)
            .expectNext(Map.of())
            .verifyComplete();
    }
}
