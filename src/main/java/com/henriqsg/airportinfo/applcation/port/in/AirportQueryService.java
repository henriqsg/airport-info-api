package com.henriqsg.airportinfo.applcation.port.in;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

/**
 * Input port for airport query operations.
 * Defines use cases for retrieving airport information.
 */
public interface AirportQueryService {
    
    /**
     * Retrieves airports by ICAO codes.
     * 
     * @param icaos Set of ICAO airport codes (3-4 uppercase letters)
     * @return Map of ICAO codes to corresponding airport lists
     */
    Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos);
}