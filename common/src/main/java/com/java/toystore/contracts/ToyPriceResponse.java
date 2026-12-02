package com.java.toystore.contracts;

import java.math.BigDecimal;

public record ToyPriceResponse(
        Integer toyId,
        String sku,
        String name,
        BigDecimal price,
        String currency
) {
}
