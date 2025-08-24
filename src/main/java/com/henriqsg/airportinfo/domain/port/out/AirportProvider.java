package com.henriqsg.airportinfo.domain.port.out;


import java.util.Map;
import java.util.List;
import java.util.Set;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

public interface AirportProvider {
    Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos);    
}
