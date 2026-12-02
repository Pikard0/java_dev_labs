package com.java.toystore.batch;

public class InvalidImportRowException extends RuntimeException {

    public InvalidImportRowException(String message) {
        super(message);
    }
}
