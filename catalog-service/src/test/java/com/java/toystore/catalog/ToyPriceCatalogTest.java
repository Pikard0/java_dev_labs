package com.java.toystore.catalog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ToyPriceCatalogTest {

    private final ToyPriceCatalog catalog = new ToyPriceCatalog();

    @Test
    void findAllReturnsConfiguredToys() {
        assertThat(catalog.findAll()).hasSize(2);
        assertThat(catalog.findAll().get(0).getSku()).isEqualTo("TOY-001");
    }

    @Test
    void findPriceReturnsPriceForKnownToy() {
        assertThat(catalog.findPrice(2).price()).isEqualByComparingTo("19.50");
        assertThat(catalog.findPrice(2).currency()).isEqualTo("UAH");
    }

    @Test
    void findPriceRejectsUnknownToy() {
        assertThatThrownBy(() -> catalog.findPrice(99))
                .isInstanceOf(ToyPriceNotFoundException.class)
                .hasMessageContaining("99");
    }
}
