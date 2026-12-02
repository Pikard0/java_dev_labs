package com.java.toystore.interservice;

import com.java.toystore.contracts.price.GetToyPriceResponse;
import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GrpcPriceLookupAdapterTest {

    @Mock
    private PriceLookupServiceGrpc.PriceLookupServiceBlockingStub client;

    @Test
    void lookup_usesConfiguredDeadlineAndMapsResponse() {
        InterserviceProperties properties = properties(250);
        when(client.withDeadlineAfter(anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(client);
        when(client.getToyPrice(any())).thenReturn(GetToyPriceResponse.newBuilder()
                .setToyId(1)
                .setSku("TOY-001")
                .setName("Wooden train")
                .setCurrency("UAH")
                .setPriceMinor(2490)
                .build());

        ToyPrice result = new GrpcPriceLookupAdapter(client, properties).lookup(1);

        assertThat(result.price()).isEqualByComparingTo(new BigDecimal("24.90"));
        verify(client).withDeadlineAfter(250, TimeUnit.MILLISECONDS);
    }

    @Test
    void lookup_mapsNotFoundStatus() {
        InterserviceProperties properties = properties(1000);
        when(client.withDeadlineAfter(anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(client);
        when(client.getToyPrice(any())).thenThrow(new StatusRuntimeException(Status.NOT_FOUND));

        assertThrows(PriceLookupNotFoundException.class, () -> new GrpcPriceLookupAdapter(client, properties).lookup(9));
    }

    @Test
    void lookup_mapsDeadlineToUnavailable() {
        InterserviceProperties properties = properties(1000);
        when(client.withDeadlineAfter(anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(client);
        when(client.getToyPrice(any())).thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        assertThrows(PriceLookupUnavailableException.class, () -> new GrpcPriceLookupAdapter(client, properties).lookup(1));
    }

    private InterserviceProperties properties(long deadline) {
        InterserviceProperties properties = new InterserviceProperties();
        properties.setGrpcDeadlineMillis(deadline);
        return properties;
    }
}
