package com.henriqsg.airportinfo.domain.port.out;


import java.util.Map;
import java.util.List;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

public interface AirportProvider {
    Mono<Map<String, List<Airport>>> getAirportsByIcao(List<String> icaos);    
}
