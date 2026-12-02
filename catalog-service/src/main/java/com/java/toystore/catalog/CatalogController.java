package com.java.toystore.catalog;

import com.java.toystore.contracts.ToyPriceResponse;
import com.java.toystore.domain.dto.ToyResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final ProcessedOrderEventStore eventStore;
    private final ToyPriceCatalog toyPriceCatalog;

    @GetMapping("/health")
    public String health() {
        return "catalog-service is running";
    }

    @GetMapping("/toys")
    public List<ToyResponse> listToys() {
        return toyPriceCatalog.findAll();
    }

    @GetMapping("/toys/{toyId}/price")
    public ToyPriceResponse toyPrice(@org.springframework.web.bind.annotation.PathVariable Integer toyId) {
        return toyPriceCatalog.findPrice(toyId);
    }

    @GetMapping("/order-events")
    public List<com.java.toystore.messaging.OrderPlacedEvent> processedOrderEvents() {
        return eventStore.findAll();
    }
}
