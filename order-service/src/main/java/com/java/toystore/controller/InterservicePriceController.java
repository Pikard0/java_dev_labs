package com.java.toystore.controller;

import com.java.toystore.interservice.PriceLookup;
import com.java.toystore.interservice.ToyPrice;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interservice")
@RequiredArgsConstructor
public class InterservicePriceController {

    private final PriceLookup priceLookup;

    @GetMapping("/toys/{toyId}/price")
    public ToyPrice getToyPrice(@PathVariable Integer toyId) {
        return priceLookup.lookup(toyId);
    }
}
