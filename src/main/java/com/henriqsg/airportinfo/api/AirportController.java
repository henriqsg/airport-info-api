package com.henriqsg.airportinfo.api;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponse;
import com.henriqsg.airportinfo.api.dto.AirportDetailApiResponseMapper;
import com.henriqsg.airportinfo.application.service.DefaultAirportQueryService;

import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import org.springframework.validation.annotation.Validated;

@RestController
@RequestMapping("/airports")
@RequiredArgsConstructor
@Validated
@Slf4j
class AirportController {

  private final DefaultAirportQueryService service;

  @GetMapping
  public Mono<Map<String, List<AirportDetailApiResponse>>> byIcaos(
      @RequestParam("icao")
      Set<@Pattern(regexp = "[A-Z]{3,4}") String> icaos) {

      log.info("Airport query request received for {} ICAO codes", icaos.size());

      return service.getAirportsByIcao(icaos)
        .map(AirportDetailApiResponseMapper::toResponse);
}
}