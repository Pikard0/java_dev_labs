package com.java.toystore.interservice;

public class PriceLookupUnavailableException extends RuntimeException {

    public PriceLookupUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
