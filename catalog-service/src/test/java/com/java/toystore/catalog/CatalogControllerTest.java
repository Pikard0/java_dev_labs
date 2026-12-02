package com.java.toystore.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.when;

@WebMvcTest(CatalogController.class)
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProcessedOrderEventStore eventStore;

    @MockBean
    private ToyPriceCatalog toyPriceCatalog;

    @Test
    void healthEndpointConfirmsCatalogServiceIsAvailable() throws Exception {
        mockMvc.perform(get("/api/catalog/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("catalog-service is running"));
    }

    @Test
    void toysEndpointReturnsSharedToyResponseDto() throws Exception {
        when(toyPriceCatalog.findAll()).thenReturn(java.util.List.of(
                new com.java.toystore.domain.dto.ToyResponse(1, "TOY-001", "Wooden train", "vehicles", "Toy Store", "3+", new java.math.BigDecimal("24.90"), 12),
                new com.java.toystore.domain.dto.ToyResponse(2, "TOY-002", "Building blocks", "construction", "Toy Store", "5+", new java.math.BigDecimal("19.50"), 8)
        ));
        mockMvc.perform(get("/api/catalog/toys"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("TOY-001"))
                .andExpect(jsonPath("$[1].name").value("Building blocks"));
    }

    @Test
    void priceEndpointReturnsPriceOwnedByCatalogService() throws Exception {
        when(toyPriceCatalog.findPrice(1)).thenReturn(new com.java.toystore.contracts.ToyPriceResponse(
                1, "TOY-001", "Wooden train", new java.math.BigDecimal("24.90"), "UAH"));

        mockMvc.perform(get("/api/catalog/toys/1/price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("TOY-001"))
                .andExpect(jsonPath("$.price").value(24.90));
    }
}
