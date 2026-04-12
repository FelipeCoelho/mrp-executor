package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.vo.Price;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;

@ApplicationScoped
public class PriceCalculationService {
    private final MaterialRepository materialRepository;

    public PriceCalculationService(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    // Cálculo 8.1.1: Preço Fábrica sem Repasse
    public Price calculateFactoryPriceWithoutSurcharge(Material material) {
        return material.priceWithoutSurcharge();
    }

    // Cálculo 8.1.2: Preço Líquido (com descontos)
    public Price calculateNetPrice(
        Material material,
        BigDecimal discountZra1Percentage,
        BigDecimal discountZra2Percentage
    ) {
        Price priceWithoutSurcharge = material.priceWithoutSurcharge();
        BigDecimal totalDiscountPercentage = discountZra1Percentage.add(discountZra2Percentage);
        return priceWithoutSurcharge.applyDiscount(totalDiscountPercentage);
    }
}
