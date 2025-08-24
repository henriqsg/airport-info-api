package com.henriqsg.airportinfo.domain.port.out;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

/**
 * Output port for external airport data access.
 * Abstracts communication with external airport details services.
 */
public interface AirportProvider {
    
    /**
     * Fetches airport data from external sources by ICAO codes.
     * 
     * @param icaos Set of ICAO airport codes to query
     * @return Map of ICAO codes to airport data from external services
     */
    Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos);
}
