package com.henriqsg.airportinfo.infrastructure.http;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.channel.ChannelOption;

import reactor.netty.http.client.HttpClient;

@Configuration
public class HttpClientConfig {

  @Bean
  public HttpClient httpClient() {
    return HttpClient.create()
        .compress(true)
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5_000)
        .responseTimeout(Duration.ofSeconds(5));
  }

  @Bean
  public WebClient webClient(HttpClient http) {
    return WebClient.builder()
        .clientConnector(new ReactorClientHttpConnector(http))
        .defaultHeader(HttpHeaders.USER_AGENT, "airport-info-api/1.0")
        .codecs(c -> c.defaultCodecs().maxInMemorySize(256 * 1024))
        .build();
  }
}