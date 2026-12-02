package com.java.toystore.batch;

import java.math.BigDecimal;

public record ImportRow(
        String sku,
        String name,
        String category,
        String brand,
        String recommendedAge,
        BigDecimal price,
        int stock
) {
}
