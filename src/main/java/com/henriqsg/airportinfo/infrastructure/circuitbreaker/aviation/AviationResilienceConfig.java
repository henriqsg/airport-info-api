package com.henriqsg.airportinfo.infrastructure.circuitbreaker.aviation;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;

@Configuration
public class AviationResilienceConfig {
    
    @Bean
    public TimeLimiter aviationTimeLimiter(TimeLimiterRegistry tlRegistry) {
        return tlRegistry.timeLimiter("aviation");
    }

    @Bean
    public Retry aviationRetry(RetryRegistry retryRegistry) {
        return retryRegistry.retry("aviation");
    }

    @Bean
    public CircuitBreaker aviationCb(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("aviation");
    }
}