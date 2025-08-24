package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.github.benmanes.caffeine.cache.Cache;
import com.henriqsg.airportinfo.domain.model.Airport;
import com.henriqsg.airportinfo.domain.port.out.AirportProvider;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.reactor.timelimiter.TimeLimiterOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class AviationProvider implements AirportProvider {

    private final WebClient webClient;
    private final TimeLimiter aviationTimeLimiter;
    private final Retry aviationRetry;
    private final CircuitBreaker aviationCb;
    private final Cache<String, Map<String, List<Airport>>> aviationCache;

    @Value("${providers.aviation.base-url}")
    private String baseUrl;

    @Override
    public Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos) {
        String key = cacheKey(icaos);
        Map<String, List<Airport>> hit = aviationCache.getIfPresent(key);
        
        if (hit != null) {
            log.debug("Cache hit for key: {}", key);
            return Mono.just(hit);
        }

        log.debug("Cache miss for key: {}, fetching from external service", key);

        Mono<Map<String, List<Airport>>> fetch = webClient.get()
            .uri(baseUrl + "/airports?apt=" + key)
            .retrieve()
            .bodyToMono(new ParameterizedTypeReference<Map<String, List<AviationAirportDetail>>>() {})
            .map(AviationResponseMapper::toDomain)
            .doOnNext(response -> {
                aviationCache.put(key, response);
                log.info("Successfully retrieved {} airport groups from aviation API", response.size());
            });

        return fetch
            .transformDeferred(TimeLimiterOperator.of(aviationTimeLimiter))
            .transformDeferred(RetryOperator.of(aviationRetry))
            .transformDeferred(CircuitBreakerOperator.of(aviationCb))
            .onErrorResume(ex -> getAirportsByIcaoFallback(key, ex));
    }

    private Mono<Map<String, List<Airport>>> getAirportsByIcaoFallback(String key, Throwable ex) {
        Map<String, List<Airport>> stale = aviationCache.getIfPresent(key);
        
        if (stale != null) {
            log.warn("Using stale cache data for key '{}' due to error: {}", key, ex.getMessage());
            return Mono.just(stale);
        }
        
        log.error("No fallback data available for key '{}', returning error", key);
        return Mono.error(ex);
    }
    
    private String cacheKey(Set<String> icaos) {
        return icaos.stream().map(String::toUpperCase).distinct().sorted().collect(Collectors.joining(","));
    }
}