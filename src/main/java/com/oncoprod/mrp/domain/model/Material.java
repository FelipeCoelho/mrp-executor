package com.oncoprod.mrp.domain.model;

import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;

import java.math.BigDecimal;
import java.util.Objects;

public class Material {
    private final Long id;
    private final MaterialCode code;
    private final String description;
    private final String category;
    private final Price factoryPrice;
    private final BigDecimal surcharge;
    private final boolean active;

    private Material(
        Long id,
        MaterialCode code,
        String description,
        String category,
        Price factoryPrice,
        BigDecimal surcharge,
        boolean active
    ) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.category = category;
        this.factoryPrice = factoryPrice;
        this.surcharge = surcharge;
        this.active = active;
    }

    public static Material create(
        MaterialCode code,
        String description,
        String category,
        Price factoryPrice,
        BigDecimal surcharge
    ) {
        return new Material(null, code, description, category, factoryPrice, surcharge, true);
    }

    public static Material restore(
        Long id,
        MaterialCode code,
        String description,
        String category,
        Price factoryPrice,
        BigDecimal surcharge,
        boolean active
    ) {
        return new Material(id, code, description, category, factoryPrice, surcharge, active);
    }

    // Cálculo 8.1.1: Preço Fábrica sem Repasse
    public Price priceWithoutSurcharge() {
        var surchargeAmount = factoryPrice.value()
            .multiply(surcharge)
            .divide(BigDecimal.valueOf(100));
        var newPrice = factoryPrice.value().subtract(surchargeAmount);
        return new Price(newPrice, factoryPrice.currency());
    }

    public Long id() { return id; }
    public MaterialCode code() { return code; }
    public String description() { return description; }
    public String category() { return category; }
    public Price factoryPrice() { return factoryPrice; }
    public BigDecimal surcharge() { return surcharge; }
    public boolean isActive() { return active; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Material material)) return false;
        return code.equals(material.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
