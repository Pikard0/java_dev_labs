package com.java.toystore.batch;

import com.java.toystore.domain.model.Toy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class BatchSupportTest {

    @Test
    void registryKeepsFirstExecutionForDigest() {
        ImportRegistry registry = new ImportRegistry();

        registry.remember("digest", 10L);
        registry.remember("digest", 20L);

        assertThat(registry.findExisting("digest")).isEqualTo(10L);
        assertThat(registry.findExisting("other")).isNull();
    }

    @Test
    void stateReturnsCopyOfSkipReasons() {
        ImportState state = new ImportState();
        state.addSkip("bad price");

        assertThat(state.skipReasons()).containsExactly("bad price");
    }

    @Test
    void skipListenerRecordsReadProcessAndWriteReasons() {
        ImportState state = new ImportState();
        ToyImportSkipListener listener = new ToyImportSkipListener(state);
        ImportRow row = new ImportRow("sku-1", "Ball", "games", "Brand", "5+", BigDecimal.ONE, 2);
        Toy toy = new Toy();
        toy.setSku("sku-1");

        listener.onSkipInRead(new IllegalArgumentException("bad columns"));
        listener.onSkipInProcess(row, new IllegalArgumentException("bad age"));
        listener.onSkipInWrite(toy, new IllegalArgumentException("database error"));

        assertThat(state.skipReasons()).containsExactly(
                "read: bad columns",
                "row sku=sku-1: bad age",
                "write sku=sku-1: database error");
    }
}
