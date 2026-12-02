package com.java.toystore.batch;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ImportRegistry {

    private final Map<String, Long> completedFiles = new ConcurrentHashMap<>();

    public Long findExisting(String digest) {
        return completedFiles.get(digest);
    }

    public void remember(String digest, Long executionId) {
        completedFiles.putIfAbsent(digest, executionId);
    }
}
