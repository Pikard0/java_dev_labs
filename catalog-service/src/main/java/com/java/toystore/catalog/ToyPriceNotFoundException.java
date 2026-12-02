package com.java.toystore.catalog;

public class ToyPriceNotFoundException extends RuntimeException {

    public ToyPriceNotFoundException(Integer toyId) {
        super("Toy price was not found for id " + toyId);
    }
}
