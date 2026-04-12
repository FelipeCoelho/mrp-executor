package com.oncoprod.mrp.domain.vo;

import java.math.BigDecimal;
import java.util.Objects;

public record Quantity(BigDecimal amount) {
    public Quantity {
        Objects.requireNonNull(amount, "Quantity cannot be null");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
    }

    public static Quantity zero() {
        return new Quantity(BigDecimal.ZERO);
    }

    public static Quantity of(BigDecimal value) {
        return new Quantity(value);
    }

    public Quantity add(Quantity other) {
        return new Quantity(amount.add(other.amount));
    }

    public Quantity subtract(Quantity other) {
        if (amount.compareTo(other.amount) < 0) {
            return zero();
        }
        return new Quantity(amount.subtract(other.amount));
    }

    public boolean isGreaterThan(Quantity other) {
        return amount.compareTo(other.amount) > 0;
    }

    public boolean isLessThan(Quantity other) {
        return amount.compareTo(other.amount) < 0;
    }
}
