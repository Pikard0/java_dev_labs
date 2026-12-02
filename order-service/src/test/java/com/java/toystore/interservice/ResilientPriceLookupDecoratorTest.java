package com.java.toystore.interservice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResilientPriceLookupDecoratorTest {

    @Test
    void decoratorKeepsTheSamePortAndResilienceAnnotations() throws Exception {
        var method = ResilientPriceLookupDecorator.class.getDeclaredMethod("lookup", Integer.class);

        assertThat(new ResilientPriceLookupDecorator(id -> new ToyPrice(
                id, "TOY-001", "Train", java.math.BigDecimal.TEN, "UAH")).lookup(1).price())
                .isEqualByComparingTo("10");
        assertThat(method.isAnnotationPresent(Retry.class)).isTrue();
        assertThat(method.isAnnotationPresent(CircuitBreaker.class)).isTrue();
    }

    @Test
    void fallbackConvertsUnavailableStateToApplicationException() throws Exception {
        var decorator = new ResilientPriceLookupDecorator(id -> {
            throw new PriceLookupUnavailableException("catalog down", new RuntimeException());
        });
        var fallback = ResilientPriceLookupDecorator.class.getDeclaredMethod(
                "fallback", Integer.class, Exception.class);
        fallback.setAccessible(true);

        assertThatThrownBy(() -> fallback.invoke(decorator, 1, new RuntimeException("open")))
                .hasCauseInstanceOf(PriceLookupUnavailableException.class);
    }
}
