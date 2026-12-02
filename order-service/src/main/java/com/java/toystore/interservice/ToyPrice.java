package com.java.toystore.interservice;

import java.math.BigDecimal;

public record ToyPrice(
        Integer toyId,
        String sku,
        String name,
        BigDecimal price,
        String currency
) {
}
