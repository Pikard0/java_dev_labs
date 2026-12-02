package com.java.toystore.interservice;

public interface PriceLookup {

    ToyPrice lookup(Integer toyId);
}
