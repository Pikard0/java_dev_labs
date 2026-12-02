package com.java.toystore.interservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ResilientPriceLookupDecorator implements PriceLookup {

    private final PriceLookup delegate;

    @Override
    @Retry(name = "catalogPriceLookup")
    @CircuitBreaker(name = "catalogPriceLookup", fallbackMethod = "fallback")
    public ToyPrice lookup(Integer toyId) {
        return delegate.lookup(toyId);
    }

    private ToyPrice fallback(Integer toyId, Exception exception) {
        if (exception instanceof PriceLookupNotFoundException notFound) {
            throw notFound;
        }
        throw new PriceLookupUnavailableException(
                "Catalog price lookup is temporarily unavailable", exception);
    }
}
