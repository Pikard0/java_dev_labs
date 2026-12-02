package com.java.toystore.interservice;

import com.java.toystore.contracts.ToyPriceResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestPriceLookupAdapterTest {

    @Mock
    private CatalogHttpClient client;

    @Test
    void lookup_mapsCatalogResponse() {
        when(client.getToyPrice(1)).thenReturn(
                new ToyPriceResponse(1, "TOY-001", "Wooden train", new BigDecimal("24.90"), "UAH"));

        ToyPrice result = new RestPriceLookupAdapter(client).lookup(1);

        assertThat(result).isEqualTo(
                new ToyPrice(1, "TOY-001", "Wooden train", new BigDecimal("24.90"), "UAH"));
    }

    @Test
    void lookup_convertsNotFoundToApplicationException() {
        when(client.getToyPrice(9)).thenThrow(HttpClientErrorException.create(
                HttpStatus.NOT_FOUND, "missing", null, new byte[0], StandardCharsets.UTF_8));

        assertThrows(PriceLookupNotFoundException.class, () -> new RestPriceLookupAdapter(client).lookup(9));
    }

    @Test
    void lookup_convertsConnectionFailureToApplicationException() {
        when(client.getToyPrice(1)).thenThrow(new org.springframework.web.client.ResourceAccessException("connection refused"));

        assertThrows(PriceLookupUnavailableException.class, () -> new RestPriceLookupAdapter(client).lookup(1));
    }
}
