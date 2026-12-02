package com.java.toystore.interservice;

import com.java.toystore.contracts.ToyPriceResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;

@RequiredArgsConstructor
public class RestPriceLookupAdapter implements PriceLookup {

    private final CatalogHttpClient catalogHttpClient;

    @Override
    public ToyPrice lookup(Integer toyId) {
        try {
            return map(catalogHttpClient.getToyPrice(toyId));
        } catch (HttpClientErrorException.NotFound exception) {
            throw new PriceLookupNotFoundException(toyId);
        } catch (HttpStatusCodeException exception) {
            throw unavailable(exception);
        } catch (RestClientException exception) {
            throw unavailable(exception);
        }
    }

    private ToyPrice map(ToyPriceResponse response) {
        return new ToyPrice(response.toyId(), response.sku(), response.name(), response.price(), response.currency());
    }

    private PriceLookupUnavailableException unavailable(Exception exception) {
        return new PriceLookupUnavailableException("Catalog service is unavailable through REST", exception);
    }
}
