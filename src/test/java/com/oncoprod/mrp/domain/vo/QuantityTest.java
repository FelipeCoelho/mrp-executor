package com.oncoprod.mrp.domain.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Quantity Value Object Tests")
class QuantityTest {

    @Test
    @DisplayName("Should create quantity with valid decimal amount")
    void shouldCreateQuantity() {
        var qty = Quantity.of(new BigDecimal("100.50"));
        assertThat(qty.amount()).isEqualByComparingTo(new BigDecimal("100.50"));
    }

    @Test
    @DisplayName("Should create zero quantity")
    void shouldCreateZeroQuantity() {
        var qty = Quantity.zero();
        assertThat(qty.amount()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should add quantities correctly")
    void shouldAddQuantities() {
        var qty1 = Quantity.of(BigDecimal.TEN);
        var qty2 = Quantity.of(BigDecimal.valueOf(5));

        var result = qty1.add(qty2);

        assertThat(result.amount())
            .isEqualByComparingTo(BigDecimal.valueOf(15));
    }

    @Test
    @DisplayName("Should subtract quantities correctly")
    void shouldSubtractQuantities() {
        var qty1 = Quantity.of(BigDecimal.valueOf(20));
        var qty2 = Quantity.of(BigDecimal.TEN);

        var result = qty1.subtract(qty2);

        assertThat(result.amount())
            .isEqualByComparingTo(BigDecimal.TEN);
    }

    @Test
    @DisplayName("Should subtract quantities with min value of zero")
    void shouldSubtractWithMinZero() {
        var qty1 = Quantity.of(BigDecimal.TEN);
        var qty2 = Quantity.of(BigDecimal.valueOf(20));

        var result = qty1.subtract(qty2);

        assertThat(result.amount())
            .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Should throw exception when quantity is negative")
    void shouldThrowExceptionWhenNegative() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> new Quantity(BigDecimal.valueOf(-5)))
            .withMessage("Quantity cannot be negative");
    }

    @Test
    @DisplayName("Should throw exception when quantity is null")
    void shouldThrowExceptionWhenNull() {
        assertThatNullPointerException()
            .isThrownBy(() -> new Quantity(null))
            .withMessage("Quantity cannot be null");
    }

    @Test
    @DisplayName("Should compare quantities correctly")
    void shouldCompareQuantities() {
        var bigger = Quantity.of(BigDecimal.valueOf(20));
        var smaller = Quantity.of(BigDecimal.TEN);

        assertThat(bigger.isGreaterThan(smaller)).isTrue();
        assertThat(smaller.isLessThan(bigger)).isTrue();
        assertThat(smaller.isGreaterThan(bigger)).isFalse();
    }
}
