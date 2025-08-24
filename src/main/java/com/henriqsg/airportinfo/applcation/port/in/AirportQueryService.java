package com.henriqsg.airportinfo.applcation.port.in;

import java.util.List;
import java.util.Map;

import com.henriqsg.airportinfo.domain.model.Airport;

import reactor.core.publisher.Mono;

public interface AirportQueryService {
    Mono<Map<String, List<Airport>>> getAirportsByIcao(List<String> icaos);
}