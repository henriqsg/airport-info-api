package com.henriqsg.airportinfo.infrastructure.provider.aviation;

import com.henriqsg.airportinfo.TestDataFactory;
import com.henriqsg.airportinfo.domain.model.Airport;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AviationResponseMapperTest {

    @Test
    void toDomain_shouldMapSingleAirportDetail() {
        // Given
        AviationAirportDetail detail = TestDataFactory.createTestAviationAirportDetail();

        // When
        Airport result = AviationResponseMapper.toDomain(detail);

        // Then
        assertThat(result)
            .usingRecursiveComparison()
            .isEqualTo(detail);
    }

    @Test
    void toDomain_shouldMapMultipleAirports() {
        // Given
        AviationAirportDetail detail1 = TestDataFactory.createAviationAirportDetail1();
        AviationAirportDetail detail2 = TestDataFactory.createAviationAirportDetail2();

        Map<String, List<AviationAirportDetail>> response = Map.of(
            "KAP1", List.of(detail1),
            "KAP2", List.of(detail2)
        );

        // When
        Map<String, List<Airport>> result = AviationResponseMapper.toDomain(response);

        // Then
        assertThat(result)
            .hasSize(2)
            .containsKeys("KAP1", "KAP2");

        // Check first airport
        List<Airport> airports1 = result.get("KAP1");
        assertThat(airports1)
            .hasSize(1)
            .first()
            .usingRecursiveComparison()
            .isEqualTo(detail1);

        // Check second airport
        List<Airport> airports2 = result.get("KAP2");
        assertThat(airports2)
            .hasSize(1)
            .first()
            .usingRecursiveComparison()
            .isEqualTo(detail2);
    }

    @Test
    void toDomain_shouldHandleEmptyResponse() {
        // Given
        Map<String, List<AviationAirportDetail>> response = Map.of();

        // When
        Map<String, List<Airport>> result = AviationResponseMapper.toDomain(response);

        // Then
        assertThat(result).isEmpty();
    }

    @Test
    void toDomain_shouldHandleNullValues() {
        // Given
        AviationAirportDetail detail = TestDataFactory.createNullAviationAirportDetail();

        // When
        Airport result = AviationResponseMapper.toDomain(detail);

        // Then
        assertThat(result)
            .usingRecursiveComparison()
            .isEqualTo(detail);
    }

    @Test
    void toDomain_shouldHandleMultipleAirportsPerIcao() {
        // Given
        AviationAirportDetail detail1 = TestDataFactory.createAviationAirportDetail1();
        AviationAirportDetail detail2 = TestDataFactory.createAviationHeliportDetail();

        Map<String, List<AviationAirportDetail>> response = Map.of(
            "KAP1", List.of(detail1, detail2)
        );

        // When
        Map<String, List<Airport>> result = AviationResponseMapper.toDomain(response);

        // Then
        assertThat(result)
            .hasSize(1)
            .containsKeys("KAP1");

        List<Airport> airports = result.get("KAP1");
        assertThat(airports)
            .hasSize(2)
            .satisfies(airportList -> {
                assertThat(airportList.get(0))
                    .usingRecursiveComparison()
                    .isEqualTo(detail1);
                assertThat(airportList.get(1))
                    .usingRecursiveComparison()
                    .isEqualTo(detail2);
            });
    }
}
