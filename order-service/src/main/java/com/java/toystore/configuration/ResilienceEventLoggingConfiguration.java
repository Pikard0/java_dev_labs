package com.java.toystore.configuration;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class ResilienceEventLoggingConfiguration {

    private final RetryRegistry retryRegistry;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @PostConstruct
    void registerListeners() {
        retryRegistry.getAllRetries().forEach(retry -> retry.getEventPublisher().onRetry(event ->
                log.warn("Resilience retry: name={}, attempt={}, cause={}",
                        event.getName(), event.getNumberOfRetryAttempts(), event.getLastThrowable())));
        circuitBreakerRegistry.getAllCircuitBreakers().forEach(circuitBreaker ->
                circuitBreaker.getEventPublisher().onStateTransition(event ->
                        log.warn("Circuit breaker state changed: name={}, transition={}",
                                event.getCircuitBreakerName(), event.getStateTransition())));
    }
}
