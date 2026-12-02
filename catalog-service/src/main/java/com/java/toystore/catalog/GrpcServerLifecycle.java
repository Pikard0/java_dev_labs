package com.java.toystore.catalog;

import com.java.toystore.contracts.price.PriceLookupServiceGrpc;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class GrpcServerLifecycle implements SmartLifecycle {

    private final PriceLookupGrpcService priceLookupGrpcService;

    @Value("${toy-store.interservice.grpc.port:9091}")
    private int port;

    private volatile Server server;

    @Override
    public void start() {
        try {
            server = NettyServerBuilder.forPort(port)
                    .addService((PriceLookupServiceGrpc.PriceLookupServiceImplBase) priceLookupGrpcService)
                    .build()
                    .start();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not start gRPC server on port " + port, exception);
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return server != null && !server.isShutdown();
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }
}
