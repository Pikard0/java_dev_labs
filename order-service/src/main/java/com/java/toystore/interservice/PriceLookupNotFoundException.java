package com.java.toystore.interservice;

public class PriceLookupNotFoundException extends RuntimeException {

    public PriceLookupNotFoundException(Integer toyId) {
        super("Price was not found for toy " + toyId);
    }

    public PriceLookupNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
