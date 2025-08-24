package com.henriqsg.airportinfo.applcation.port.in;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

public interface AirportQueryService {
    Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos);
}