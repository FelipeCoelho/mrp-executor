package com.oncoprod.mrp.domain.vo;

import java.math.BigDecimal;
import java.util.Objects;

public record Price(BigDecimal value, String currency) {
    public Price {
        Objects.requireNonNull(value, "Price value cannot be null");
        Objects.requireNonNull(currency, "Currency cannot be null");
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
    }

    public static Price ofBRL(BigDecimal value) {
        return new Price(value, "BRL");
    }

    public Price applyDiscount(BigDecimal discountPercentage) {
        var factor = BigDecimal.ONE.subtract(
            discountPercentage.divide(BigDecimal.valueOf(100))
        );
        return new Price(value.multiply(factor), currency);
    }

    public BigDecimal multiply(Quantity quantity) {
        return value.multiply(quantity.amount());
    }
}
