package com.oncoprod.mrp.domain.vo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Price Value Object Tests")
class PriceTest {

    @Test
    @DisplayName("Should create price in BRL")
    void shouldCreatePriceInBRL() {
        var price = Price.ofBRL(BigDecimal.valueOf(100));

        assertThat(price.value())
            .isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(price.currency()).isEqualTo("BRL");
    }

    @Test
    @DisplayName("Should throw exception when value is null")
    void shouldThrowExceptionWhenValueNull() {
        assertThatNullPointerException()
            .isThrownBy(() -> new Price(null, "BRL"))
            .withMessage("Price value cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when currency is null")
    void shouldThrowExceptionWhenCurrencyNull() {
        assertThatNullPointerException()
            .isThrownBy(() -> new Price(BigDecimal.TEN, null))
            .withMessage("Currency cannot be null");
    }

    @Test
    @DisplayName("Should throw exception when value is negative")
    void shouldThrowExceptionWhenNegative() {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> Price.ofBRL(BigDecimal.valueOf(-1)))
            .withMessage("Price cannot be negative");
    }

    @Test
    @DisplayName("Should apply discount correctly")
    void shouldApplyDiscount() {
        var price = Price.ofBRL(BigDecimal.valueOf(100));
        var discountedPrice = price.applyDiscount(BigDecimal.valueOf(20));

        assertThat(discountedPrice.value())
            .isEqualByComparingTo(BigDecimal.valueOf(80));
    }

    @Test
    @DisplayName("Should multiply quantity by price")
    void shouldMultiplyQuantityByPrice() {
        var price = Price.ofBRL(BigDecimal.valueOf(100));
        var qty = Quantity.of(BigDecimal.valueOf(5));

        var result = price.multiply(qty);

        assertThat(result)
            .isEqualByComparingTo(BigDecimal.valueOf(500));
    }

    @Test
    @DisplayName("Should preserve currency after applying discount")
    void shouldPreserveCurrencyAfterDiscount() {
        var price = Price.ofBRL(BigDecimal.valueOf(100));
        var discounted = price.applyDiscount(BigDecimal.valueOf(10));

        assertThat(discounted.currency()).isEqualTo("BRL");
    }
}
