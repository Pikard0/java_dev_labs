package com.java.toystore.interservice;

import com.java.toystore.contracts.price.GetToyPriceRequest;
import com.java.toystore.contracts.price.GetToyPriceResponse;
import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class GrpcPriceLookupAdapter implements PriceLookup {

    private final PriceLookupServiceGrpc.PriceLookupServiceBlockingStub client;
    private final InterserviceProperties properties;

    @Override
    public ToyPrice lookup(Integer toyId) {
        try {
            GetToyPriceResponse response = client
                    .withDeadlineAfter(properties.getGrpcDeadlineMillis(), TimeUnit.MILLISECONDS)
                    .getToyPrice(GetToyPriceRequest.newBuilder().setToyId(toyId).build());
            return new ToyPrice(
                    response.getToyId(),
                    response.getSku(),
                    response.getName(),
                    BigDecimal.valueOf(response.getPriceMinor(), 2),
                    response.getCurrency());
        } catch (StatusRuntimeException exception) {
            if (exception.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new PriceLookupNotFoundException(toyId);
            }
            throw new PriceLookupUnavailableException("Catalog service is unavailable through gRPC", exception);
        }
    }
}
