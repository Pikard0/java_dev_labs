package com.java.toystore.interservice;

import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@EnableConfigurationProperties(InterserviceProperties.class)
public class InterserviceClientConfiguration {

    @Bean
    public CatalogHttpClient catalogHttpClient(InterserviceProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.getHttpConnectTimeoutMillis());
        requestFactory.setReadTimeout(properties.getHttpReadTimeoutMillis());
        RestClient restClient = RestClient.builder()
                .baseUrl(properties.getRestBaseUrl())
                .requestFactory(requestFactory)
                .build();
        return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(restClient))
                .build()
                .createClient(CatalogHttpClient.class);
    }

    @Bean(destroyMethod = "shutdownNow")
    public ManagedChannel catalogGrpcChannel(InterserviceProperties properties) {
        return ManagedChannelBuilder.forAddress(properties.getGrpcHost(), properties.getGrpcPort())
                .usePlaintext()
                .build();
    }

    @Bean
    public PriceLookupServiceGrpc.PriceLookupServiceBlockingStub catalogGrpcClient(ManagedChannel channel) {
        return PriceLookupServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public RestPriceLookupAdapter restPriceLookupAdapter(CatalogHttpClient client) {
        return new RestPriceLookupAdapter(client);
    }

    @Bean
    public GrpcPriceLookupAdapter grpcPriceLookupAdapter(
            PriceLookupServiceGrpc.PriceLookupServiceBlockingStub client,
            InterserviceProperties properties) {
        return new GrpcPriceLookupAdapter(client, properties);
    }

    @Bean
    public PriceLookup selectedPriceLookup(
            InterserviceProperties properties,
            RestPriceLookupAdapter restAdapter,
            GrpcPriceLookupAdapter grpcAdapter) {
        return switch (properties.getAdapter().toLowerCase()) {
            case "rest" -> restAdapter;
            case "grpc" -> grpcAdapter;
            default -> throw new IllegalStateException(
                    "Unsupported toy-store.interservice.adapter: " + properties.getAdapter());
        };
    }

    @Bean
    @Primary
    public PriceLookup priceLookup(@Qualifier("selectedPriceLookup") PriceLookup selectedPriceLookup) {
        return new ResilientPriceLookupDecorator(selectedPriceLookup);
    }
}
