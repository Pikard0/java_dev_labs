package com.java.toystore.catalog;

import com.java.toystore.contracts.price.GetToyPriceRequest;
import com.java.toystore.contracts.price.GetToyPriceResponse;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

class PriceLookupGrpcServiceTest {

    private final ToyPriceCatalog catalog = new ToyPriceCatalog();
    private final PriceLookupGrpcService service = new PriceLookupGrpcService(catalog);

    @Test
    void getToyPriceReturnsCatalogValue() {
        StreamObserver<GetToyPriceResponse> observer = mock(StreamObserver.class);

        service.getToyPrice(GetToyPriceRequest.newBuilder().setToyId(1).build(), observer);

        ArgumentCaptor<GetToyPriceResponse> response = ArgumentCaptor.forClass(GetToyPriceResponse.class);
        verify(observer).onNext(response.capture());
        verify(observer).onCompleted();
        assertThat(response.getValue().getSku()).isEqualTo("TOY-001");
        assertThat(response.getValue().getPriceMinor()).isEqualTo(2490);
    }

    @Test
    void getToyPriceReturnsNotFoundStatusForUnknownToy() {
        StreamObserver<GetToyPriceResponse> observer = mock(StreamObserver.class);

        service.getToyPrice(GetToyPriceRequest.newBuilder().setToyId(99).build(), observer);

        ArgumentCaptor<Throwable> error = ArgumentCaptor.forClass(Throwable.class);
        verify(observer).onError(error.capture());
        verify(observer, never()).onNext(org.mockito.ArgumentMatchers.any());
        assertThat(Status.fromThrowable(error.getValue()).getCode()).isEqualTo(Status.Code.NOT_FOUND);
    }
}
