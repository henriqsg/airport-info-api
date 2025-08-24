package com.henriqsg.airportinfo.api;

import com.henriqsg.airportinfo.TestDataFactory;
import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponse;
import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponseMapper;
import com.henriqsg.airportinfo.domain.model.Airport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AirportDetailApiResponseMapperTest {

    @Test
    void toResponse_shouldMapSingleAirport() {
        // Given
        Airport airport = TestDataFactory.createTestAirport();

        // When
        AirportDetailApiResponse result = AirportDetailApiResponseMapper.toResponse(airport);

        // Then
        assertThat(result)
            .usingRecursiveComparison()
            .isEqualTo(airport);
    }

    @Test
    void toResponse_shouldMapMultipleAirports() {
        // Given
        Airport airport1 = TestDataFactory.createAirport1();
        Airport airport2 = TestDataFactory.createAirport2();

        Map<String, List<Airport>> airports = Map.of(
            "KAP1", List.of(airport1),
            "KAP2", List.of(airport2)
        );

        // When
        Map<String, List<AirportDetailApiResponse>> result = AirportDetailApiResponseMapper.toResponse(airports);

        // Then
        assertThat(result)
            .hasSize(2)
            .containsKeys("KAP1", "KAP2");

        // Check first airport
        List<AirportDetailApiResponse> responses1 = result.get("KAP1");
        assertThat(responses1)
            .hasSize(1)
            .first()
            .usingRecursiveComparison()
            .isEqualTo(airport1);

        // Check second airport
        List<AirportDetailApiResponse> responses2 = result.get("KAP2");
        assertThat(responses2)
            .hasSize(1)
            .first()
            .usingRecursiveComparison()
            .isEqualTo(airport2);
    }

    @Test
    void toResponse_shouldHandleEmptyAirports() {
        // Given
        Map<String, List<Airport>> airports = Map.of();

        // When
        Map<String, List<AirportDetailApiResponse>> result = AirportDetailApiResponseMapper.toResponse(airports);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void toResponse_shouldHandleNullValues() {
        // Given
        Airport airport = TestDataFactory.createNullAirport();

        // When
        AirportDetailApiResponse result = AirportDetailApiResponseMapper.toResponse(airport);

        // Then
        assertThat(result)
            .usingRecursiveComparison()
            .isEqualTo(airport);
    }

    @Test
    void toResponse_shouldHandleMultipleAirportsPerIcao() {
        // Given
        Airport airport1 = TestDataFactory.createAirport1();
        Airport airport2 = TestDataFactory.createHeliport();

        Map<String, List<Airport>> airports = Map.of(
            "KAP1", List.of(airport1, airport2)
        );

        // When
        Map<String, List<AirportDetailApiResponse>> result = AirportDetailApiResponseMapper.toResponse(airports);

        // Then
        assertThat(result)
            .hasSize(1)
            .containsKeys("KAP1");

        List<AirportDetailApiResponse> responses = result.get("KAP1");
        assertThat(responses)
            .hasSize(2)
            .satisfies(airportList -> {
                assertThat(airportList.get(0))
                    .usingRecursiveComparison()
                    .isEqualTo(airport1);
                assertThat(airportList.get(1))
                    .usingRecursiveComparison()
                    .isEqualTo(airport2);
            });
    }
}
