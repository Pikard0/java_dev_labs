package com.java.toystore.batch;

import com.java.toystore.domain.model.Toy;
import com.java.toystore.repository.ToyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class ToyImportProcessor implements ItemProcessor<ImportRow, Toy> {

    private final ToyRepository toyRepository;

    @Override
    public Toy process(ImportRow row) {
        validate(row);
        Toy toy = toyRepository.findBySku(row.sku()).orElseGet(Toy::new);
        boolean unchanged = toy.getId() != null
                && row.name().equals(toy.getName())
                && row.category().equals(toy.getCategory())
                && row.brand().equals(toy.getBrand())
                && java.util.Objects.equals(row.recommendedAge(), toy.getRecommendedAge())
                && row.price().compareTo(toy.getPrice()) == 0
                && row.stock() == toy.getStock();
        if (unchanged) {
            return null;
        }
        toy.setSku(row.sku());
        toy.setName(row.name());
        toy.setCategory(row.category());
        toy.setBrand(row.brand());
        toy.setRecommendedAge(row.recommendedAge());
        toy.setPrice(row.price());
        toy.setStock(row.stock());
        return toy;
    }

    private void validate(ImportRow row) {
        if (row.sku() == null || row.sku().isBlank()) throw new InvalidImportRowException("sku is required");
        if (row.name() == null || row.name().isBlank()) throw new InvalidImportRowException("name is required for " + row.sku());
        if (row.category() == null || row.category().isBlank()) throw new InvalidImportRowException("category is required for " + row.sku());
        if (row.brand() == null || row.brand().isBlank()) throw new InvalidImportRowException("brand is required for " + row.sku());
        if (row.price() == null || row.price().compareTo(BigDecimal.ZERO) < 0) throw new InvalidImportRowException("price is invalid for " + row.sku());
        if (row.stock() < 0) throw new InvalidImportRowException("stock is invalid for " + row.sku());
    }
}
