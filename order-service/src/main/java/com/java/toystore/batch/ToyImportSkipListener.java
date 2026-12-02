package com.java.toystore.batch;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.SkipListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ToyImportSkipListener implements SkipListener<ImportRow, com.java.toystore.domain.model.Toy> {

    private final ImportState importState;

    @Override
    public void onSkipInRead(Throwable throwable) {
        importState.addSkip("read: " + throwable.getMessage());
        log.warn("Skipped CSV row while reading: {}", throwable.getMessage());
    }

    @Override
    public void onSkipInProcess(ImportRow item, Throwable throwable) {
        String reason = "row sku=" + item.sku() + ": " + throwable.getMessage();
        importState.addSkip(reason);
        log.warn("Skipped import row: {}", reason);
    }

    @Override
    public void onSkipInWrite(com.java.toystore.domain.model.Toy item, Throwable throwable) {
        String reason = "write sku=" + item.getSku() + ": " + throwable.getMessage();
        importState.addSkip(reason);
        log.warn("Skipped import write: {}", reason);
    }
}
