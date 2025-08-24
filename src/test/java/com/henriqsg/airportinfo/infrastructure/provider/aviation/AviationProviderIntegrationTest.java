package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import static com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.henriqsg.airportinfo.domain.model.Airport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest(
  classes = { AviationProvider.class, AviationProviderIntegrationTest.TestBeans.class },
  properties = {
    // point your provider to Spring WireMock server
    "providers.aviation.base-url=http://localhost:${wiremock.server.port}/v1",

    // fast CB for tests
    "resilience4j.circuitbreaker.instances.aviation.slidingWindowType=COUNT_BASED",
    "resilience4j.circuitbreaker.instances.aviation.slidingWindowSize=2",
    "resilience4j.circuitbreaker.instances.aviation.minimumNumberOfCalls=2",
    "resilience4j.circuitbreaker.instances.aviation.failureRateThreshold=50",
    "resilience4j.circuitbreaker.instances.aviation.waitDurationInOpenState=200ms",
    
})
@AutoConfigureWireMock(port = 0) // random port; exposes ${wiremock.server.port}
@Import(AviationProviderIntegrationTest.TestBeans.class)
class AviationProviderIntegrationTest {

  @TestConfiguration
  static class TestBeans {
    @Bean WebClient webClient() { return WebClient.builder().build(); }

    @Bean(name = "airportsCache")
    Cache<String, Map<String, List<Airport>>> airportsCache() {
      return Caffeine.newBuilder()
          .maximumSize(1_000)
          .expireAfterWrite(Duration.ofMinutes(1))
          .build();
    }
  }

  @Autowired AviationProvider provider;
  @Autowired Cache<String, Map<String, List<Airport>>> airportsCache;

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

  @Test
  void happyPath_miss_then_cachePut() {
    String apt = "AVL,CLT";
    stubOkFor(apt);

    StepVerifier.create(provider.getAirportsByIcao(List.of("AVL","CLT")))
        .assertNext(map -> {
          Assertions.assertTrue(map.containsKey("AVL"));
          Assertions.assertTrue(map.containsKey("CLT"));
          Assertions.assertEquals(1, map.get("CLT").size());
        })
        .verifyComplete();

    verify(getRequestedFor(urlPathEqualTo("/v1/airports"))
        .withQueryParam("apt", equalTo(apt)));

    String normalizedKey = List.of("AVL","CLT").stream()
        .map(String::toUpperCase).sorted().collect(Collectors.joining(","));
    Assertions.assertNotNull(airportsCache.getIfPresent(normalizedKey));
  }

  @Test
  void cacheHit_skipsHttp_and_keyNormalizationWorks() {
    stubOkFor("AVL,CLT");
    provider.getAirportsByIcao(List.of("AVL","CLT")).block();

    resetAllRequests(); // keep stubs, clear recorded requests

    StepVerifier.create(provider.getAirportsByIcao(List.of("clt", "avl")))
        .expectNextCount(1)
        .verifyComplete();

    verify(0, getRequestedFor(urlPathEqualTo("/v1/airports")));
  }

  @Test
  void circuitBreaker_opens_afterFailures_and_shortCircuits() {
    airportsCache.invalidateAll();

    stubFor(get(urlPathEqualTo("/v1/airports"))
        .willReturn(serverError()));

    StepVerifier.create(provider.getAirportsByIcao(List.of("AVL","CLT")))
        .expectError()
        .verify();

    StepVerifier.create(provider.getAirportsByIcao(List.of("KAVL","CLT")))
        .expectError()
        .verify();

    resetAllRequests();
    StepVerifier.create(provider.getAirportsByIcao(List.of("AVL","CLT")))
        .expectErrorMatches(ex -> ex.getClass().getSimpleName().contains("CallNotPermitted"))
        .verify();

    verify(0, getRequestedFor(urlPathEqualTo("/v1/airports")));
  }
}