package com.java.toystore.interservice;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "toy-store.interservice")
public class InterserviceProperties {

    private String adapter = "rest";
    private String restBaseUrl = "http://localhost:8082";
    private String grpcHost = "localhost";
    private int grpcPort = 9091;
    private int httpConnectTimeoutMillis = 500;
    private int httpReadTimeoutMillis = 1000;
    private long grpcDeadlineMillis = 1000;

    public String getAdapter() {
        return adapter;
    }

    public void setAdapter(String adapter) {
        this.adapter = adapter;
    }

    public String getRestBaseUrl() {
        return restBaseUrl;
    }

    public void setRestBaseUrl(String restBaseUrl) {
        this.restBaseUrl = restBaseUrl;
    }

    public String getGrpcHost() {
        return grpcHost;
    }

    public void setGrpcHost(String grpcHost) {
        this.grpcHost = grpcHost;
    }

    public int getGrpcPort() {
        return grpcPort;
    }

    public void setGrpcPort(int grpcPort) {
        this.grpcPort = grpcPort;
    }

    public int getHttpConnectTimeoutMillis() {
        return httpConnectTimeoutMillis;
    }

    public void setHttpConnectTimeoutMillis(int httpConnectTimeoutMillis) {
        this.httpConnectTimeoutMillis = httpConnectTimeoutMillis;
    }

    public int getHttpReadTimeoutMillis() {
        return httpReadTimeoutMillis;
    }

    public void setHttpReadTimeoutMillis(int httpReadTimeoutMillis) {
        this.httpReadTimeoutMillis = httpReadTimeoutMillis;
    }

    public long getGrpcDeadlineMillis() {
        return grpcDeadlineMillis;
    }

    public void setGrpcDeadlineMillis(long grpcDeadlineMillis) {
        this.grpcDeadlineMillis = grpcDeadlineMillis;
    }
}
