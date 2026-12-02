package com.java.toystore.batch;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImportLineMapperTest {

    @Test
    void mapsSevenCsvColumns() throws Exception {
        ImportRow row = new ToyImportBatchConfiguration(null, null, null, null)
                .importLineMapper()
                .mapLine("BLK-001,Blocks,blocks,Toy Store,5+,10.50,4", 2);

        assertThat(row.sku()).isEqualTo("BLK-001");
        assertThat(row.price()).isEqualByComparingTo("10.50");
    }

    @Test
    void rejectsWrongColumnCount() {
        assertThatThrownBy(() -> new ToyImportBatchConfiguration(null, null, null, null)
                .importLineMapper().mapLine("BLK-001,Blocks", 3))
                .isInstanceOf(InvalidImportRowException.class)
                .hasMessageContaining("7 columns");
    }
}
