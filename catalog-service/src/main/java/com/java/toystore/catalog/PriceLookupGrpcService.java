package com.java.toystore.catalog;

import com.java.toystore.contracts.ToyPriceResponse;
import com.java.toystore.contracts.price.GetToyPriceRequest;
import com.java.toystore.contracts.price.GetToyPriceResponse;
import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class PriceLookupGrpcService extends PriceLookupServiceGrpc.PriceLookupServiceImplBase {

    private final ToyPriceCatalog toyPriceCatalog;

    @Override
    public void getToyPrice(GetToyPriceRequest request, StreamObserver<GetToyPriceResponse> responseObserver) {
        try {
            ToyPriceResponse price = toyPriceCatalog.findPrice(request.getToyId());
            responseObserver.onNext(GetToyPriceResponse.newBuilder()
                    .setToyId(price.toyId())
                    .setSku(price.sku())
                    .setName(price.name())
                    .setCurrency(price.currency())
                    .setPriceMinor(price.price().movePointRight(2).longValueExact())
                    .build());
            responseObserver.onCompleted();
        } catch (ToyPriceNotFoundException exception) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(exception.getMessage())
                    .asRuntimeException());
        } catch (ArithmeticException exception) {
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Toy price has an invalid value")
                    .asRuntimeException());
        }
    }
}
