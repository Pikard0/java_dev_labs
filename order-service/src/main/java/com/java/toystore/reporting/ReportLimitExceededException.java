package com.java.toystore.reporting;

public class ReportLimitExceededException extends RuntimeException {

    public ReportLimitExceededException(int limit) {
        super("Звіт містить більше записів, ніж дозволено конфігурацією: " + limit);
    }
}
