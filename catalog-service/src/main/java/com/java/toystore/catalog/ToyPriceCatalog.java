package com.java.toystore.catalog;

import com.java.toystore.contracts.ToyPriceResponse;
import com.java.toystore.domain.dto.ToyResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ToyPriceCatalog {

    public List<ToyResponse> findAll() {
        return List.of(
                new ToyResponse(1, "TOY-001", "Wooden train", "vehicles", "Toy Store", "3+", new BigDecimal("24.90"), 12),
                new ToyResponse(2, "TOY-002", "Building blocks", "construction", "Toy Store", "5+", new BigDecimal("19.50"), 8)
        );
    }

    public ToyPriceResponse findPrice(Integer toyId) {
        return switch (toyId) {
            case 1 -> new ToyPriceResponse(1, "TOY-001", "Wooden train", new BigDecimal("24.90"), "UAH");
            case 2 -> new ToyPriceResponse(2, "TOY-002", "Building blocks", new BigDecimal("19.50"), "UAH");
            default -> throw new ToyPriceNotFoundException(toyId);
        };
    }
}
