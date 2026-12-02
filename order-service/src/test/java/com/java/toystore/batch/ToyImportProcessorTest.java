package com.java.toystore.batch;

import com.java.toystore.domain.model.Toy;
import com.java.toystore.repository.ToyRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ToyImportProcessorTest {

    private final ToyRepository repository = mock(ToyRepository.class);
    private final ToyImportProcessor processor = new ToyImportProcessor(repository);

    @Test
    void newRowCreatesToy() {
        when(repository.findBySku("BLK-001")).thenReturn(Optional.empty());

        Toy toy = processor.process(new ImportRow(
                "BLK-001", "Blocks", "blocks", "Toy Store", "5+", new BigDecimal("10.50"), 4));

        assertThat(toy.getSku()).isEqualTo("BLK-001");
        assertThat(toy.getStock()).isEqualTo(4);
    }

    @Test
    void unchangedExistingRowIsFiltered() {
        Toy existing = new Toy(1, "BLK-001", "Blocks", "blocks", "Toy Store", "5+", new BigDecimal("10.50"), 4);
        when(repository.findBySku("BLK-001")).thenReturn(Optional.of(existing));

        assertThat(processor.process(new ImportRow(
                "BLK-001", "Blocks", "blocks", "Toy Store", "5+", new BigDecimal("10.50"), 4))).isNull();
    }

    @Test
    void invalidRowIsRejectedForSkip() {
        assertThatThrownBy(() -> processor.process(new ImportRow(
                "", "Blocks", "blocks", "Toy Store", "5+", new BigDecimal("10.50"), 4)))
                .isInstanceOf(InvalidImportRowException.class);
    }
}
