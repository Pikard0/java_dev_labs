package com.java.toystore.interservice;

import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class InterserviceClientConfigurationTest {

    @Test
    void selectsRestAdapterFromConfiguration() {
        InterserviceProperties properties = new InterserviceProperties();
        properties.setAdapter("rest");
        RestPriceLookupAdapter rest = mock(RestPriceLookupAdapter.class);
        GrpcPriceLookupAdapter grpc = mock(GrpcPriceLookupAdapter.class);

        assertThat(new InterserviceClientConfiguration().selectedPriceLookup(properties, rest, grpc)).isSameAs(rest);
    }

    @Test
    void selectsGrpcAdapterFromConfiguration() {
        InterserviceProperties properties = new InterserviceProperties();
        properties.setAdapter("grpc");
        RestPriceLookupAdapter rest = mock(RestPriceLookupAdapter.class);
        GrpcPriceLookupAdapter grpc = mock(GrpcPriceLookupAdapter.class);

        assertThat(new InterserviceClientConfiguration().selectedPriceLookup(properties, rest, grpc)).isSameAs(grpc);
    }

    @Test
    void rejectsUnknownAdapterInsteadOfUsingFallback() {
        InterserviceProperties properties = new InterserviceProperties();
        properties.setAdapter("soap");

        assertThatThrownBy(() -> new InterserviceClientConfiguration().selectedPriceLookup(
                properties, mock(RestPriceLookupAdapter.class), mock(GrpcPriceLookupAdapter.class)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Unsupported");
    }
}
