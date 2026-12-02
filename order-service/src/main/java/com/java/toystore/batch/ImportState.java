package com.java.toystore.batch;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class ImportState {

    private final List<String> skipReasons = new CopyOnWriteArrayList<>();

    public void addSkip(String reason) {
        skipReasons.add(reason);
    }

    public List<String> skipReasons() {
        return List.copyOf(skipReasons);
    }
}
