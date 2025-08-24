package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import static com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.henriqsg.airportinfo.domain.model.Airport;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig.SlidingWindowType;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Bean;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest(
  classes = { AviationProvider.class, AviationProviderIntegrationTest.TestBeans.class },
  properties = {
    // point your provider to Spring WireMock server
    "providers.aviation.base-url=http://localhost:${wiremock.server.port}/v1",
})
@AutoConfigureWireMock(port = 0) // random port; exposes ${wiremock.server.port}
class AviationProviderIntegrationTest {

  @TestConfiguration
  static class TestBeans {
    @Bean
    WebClient webClient() {
        return WebClient.builder().build();
    }

    @Bean
    Cache<String, Map<String, List<Airport>>> airportsCache() {
        return Caffeine.newBuilder()
            .maximumSize(1_000)
            .expireAfterWrite(Duration.ofMinutes(1))
            .build();
    }

    @Bean
    CircuitBreakerRegistry registry() {
        return CircuitBreakerRegistry.ofDefaults();
    }

    @Bean
    CircuitBreaker aviationCb(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("aviation", CircuitBreakerConfig.custom()
            .slidingWindowType(SlidingWindowType.COUNT_BASED)
            .slidingWindowSize(2)
            .minimumNumberOfCalls(2)
            .failureRateThreshold(50)
            .waitDurationInOpenState(Duration.ofSeconds(4))
            .build());
    }

    @Bean
    TimeLimiter aviationTimeLimiter() {
      return TimeLimiter.of("aviation",
          TimeLimiterConfig.custom()
              .timeoutDuration(Duration.ofMillis(200))   // per attempt cap
              .cancelRunningFuture(true)
              .build());
    }

    @Bean
    Retry aviationRetry() {
      return Retry.of("aviation",
          RetryConfig.custom()
              .maxAttempts(3)                            // total tries (1 + 2 retries)
              .waitDuration(Duration.ofMillis(50))
              .retryExceptions(
                  WebClientRequestException.class,
                  WebClientResponseException.class,
                  TimeoutException.class)
              .build());
    }
  }

  @Autowired AviationProvider provider;
  @Autowired Cache<String, Map<String, List<Airport>>> aviationCache;
  @Autowired CircuitBreaker aviationCb;
  @Autowired TimeLimiter aviationTimeLimiter;
  @Autowired Retry aviationRetry;

  private static final String JSON_OK = """
  {
    "AVL": [ { "facility_name": "ASHEVILLE RGNL", "icao_ident": "AVL" } ],
    "CLT":  [ { "facility_name": "CHARLOTTE/DOUGLAS INTL", "icao_ident": "CLT" } ]
  }
  """;

  private void stubOkFor(String aptCsv) {
    stubFor(get(urlPathEqualTo("/v1/airports"))
        .withQueryParam("apt", equalTo(aptCsv))
        .willReturn(aResponse()
            .withStatus(200)
            .withHeader("Content-Type","application/json")
            .withBody(JSON_OK)));
  }

  @BeforeEach
  void resetState() {
    aviationCache.invalidateAll();  // cache isolation
    aviationCb.reset();           // CB state isolation
    reset();                        // WireMock: clear stubs + requests
  }

  @Test
  void happyPath_miss_then_cachePut() {
    String apt = "AVL,CLT";
    stubOkFor(apt);

    Set<String> icaos = Set.of("AVL","CLT");
    StepVerifier.create(provider.getAirportsByIcao(icaos))
        .assertNext(map -> {
          Assertions.assertTrue(map.containsKey("AVL"));
          Assertions.assertTrue(map.containsKey("CLT"));
          Assertions.assertEquals(1, map.get("CLT").size());
        })
        .verifyComplete();

    verify(getRequestedFor(urlPathEqualTo("/v1/airports"))
        .withQueryParam("apt", equalTo(apt)));

    String normalizedKey = icaos.stream()
        .map(String::toUpperCase).sorted().collect(Collectors.joining(","));
    Assertions.assertNotNull(aviationCache.getIfPresent(normalizedKey));
  }

  @Test
  void cacheHit_skipsHttp_and_keyNormalizationWorks() {
    stubOkFor("AVL,CLT");
    provider.getAirportsByIcao(Set.of("AVL","CLT")).block();

    resetAllRequests(); // keep stubs, clear recorded requests

    StepVerifier.create(provider.getAirportsByIcao(Set.of("CLT", "AVL")))
        .expectNextCount(1)
        .verifyComplete();

    verify(0, getRequestedFor(urlPathEqualTo("/v1/airports")));
  }

  @Test
  void circuitBreaker_opens_afterFailures_and_shortCircuits() {
      stubFor(get(urlPathEqualTo("/v1/airports"))
          .willReturn(serverError()));

      Set<String> icaos = Set.of("AVL","CLT");
      StepVerifier.create(provider.getAirportsByIcao(icaos))
          .expectError()
          .verify();

      StepVerifier.create(provider.getAirportsByIcao(icaos))
          .expectError()
          .verify();

      resetAllRequests();
      StepVerifier.create(provider.getAirportsByIcao(icaos))
          .expectErrorMatches(ex -> ex.getClass().getSimpleName().contains("CallNotPermitted"))
          .verify();

      verify(0, getRequestedFor(urlPathEqualTo("/v1/airports")));
  }

  @Test
  void timeLimiterAndRetries_timesOut_retriesAndpropagatesException() {
    var icaos = Set.of("AVL","CLT");

    stubFor(get(urlPathEqualTo("/v1/airports"))
            .withQueryParam("apt", equalTo("AVL,CLT"))
            .willReturn(aResponse()
                    .withFixedDelay(1000)
                    .withStatus(200))
    );

    StepVerifier.create(provider.getAirportsByIcao(icaos))
            .expectError(TimeoutException.class)  // TL fired
            .verify();

    // Likely multiple attempts due to Retry;
    verify(moreThanOrExactly(3), getRequestedFor(urlPathEqualTo("/v1/airports")));
  }
}