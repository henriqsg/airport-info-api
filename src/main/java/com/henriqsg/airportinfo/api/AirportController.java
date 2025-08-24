package com.henriqsg.airportinfo.api;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponse;
import com.henriqsg.airportinfo.applcation.service.DefaultAirportQueryService;

import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/airports")
@RequiredArgsConstructor
class AirportController {

  private final DefaultAirportQueryService service;

  @GetMapping
    public Mono<Map<String, List<AirportDetailApiResponse>>> byIcaos(
        @RequestParam("icao")
        List<@Pattern(regexp = "[A-Z]{4}") String> icaos) {

    return service.getAirportsByIcao(icaos)
                  .map(AirportDetailApiResponseMapper::toResponse);
}
}