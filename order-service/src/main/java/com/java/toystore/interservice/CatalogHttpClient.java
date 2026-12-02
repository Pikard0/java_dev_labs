package com.java.toystore.interservice;

import com.java.toystore.contracts.ToyPriceResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/api/catalog")
public interface CatalogHttpClient {

    @GetExchange("/toys/{toyId}/price")
    ToyPriceResponse getToyPrice(@PathVariable("toyId") Integer toyId);
}
