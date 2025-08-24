package com.henriqsg.airportinfo.applcation.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.henriqsg.airportinfo.applcation.port.in.AirportQueryService;
import com.henriqsg.airportinfo.domain.model.Airport;
import com.henriqsg.airportinfo.domain.port.out.AirportProvider;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class DefaultAirportQueryService implements AirportQueryService {

    private final AirportProvider airportProvider;

    @Override
    public Mono<Map<String, List<Airport>>> getAirportsByIcao(Set<String> icaos) {
        log.info("Processing airport query for ICAO codes: {}", icaos);
        
        return airportProvider.getAirportsByIcao(icaos)
            .doOnNext(result -> log.debug("Query completed for {} airport groups", result.size()));
    }
    
}
