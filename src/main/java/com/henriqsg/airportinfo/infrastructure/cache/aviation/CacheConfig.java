package com.henriqsg.airportinfo.infrastructure.cache.aviation;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.henriqsg.airportinfo.domain.model.Airport;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Configuration
public class CacheConfig {

  @Value("${cache.provider.aviation.cache.ttl.minutes}")
  private int cacheTtl;

  @Value("${cache.provider.aviation.cache.max-size}")
  private int cacheMaxSize;

  @Bean
  public Cache<String, Map<String, List<Airport>>> aviationCache() {
      return Caffeine.newBuilder()
          .maximumSize(cacheMaxSize)
          .expireAfterWrite(Duration.ofMinutes(cacheTtl))
          .recordStats()  
          .build();
  }
}
