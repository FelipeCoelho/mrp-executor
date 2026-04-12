package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Price Calculation Service Tests")
class PriceCalculationServiceTest {

    private PriceCalculationService service;

    @Mock
    private MaterialRepository materialRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new PriceCalculationService(materialRepository);
    }

    @Test
    @DisplayName("Should calculate factory price without surcharge")
    void shouldCalculateFactoryPriceWithoutSurcharge() {
        var factoryPrice = BigDecimal.valueOf(100);
        var surcharge = BigDecimal.TEN; // 10%

        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Test Material",
            "CATEGORY",
            Price.ofBRL(factoryPrice),
            surcharge
        );

        var result = service.calculateFactoryPriceWithoutSurcharge(material);

        // 100 - (100 * 10 / 100) = 100 - 10 = 90
        assertThat(result.value())
            .isEqualByComparingTo(BigDecimal.valueOf(90));
    }

    @Test
    @DisplayName("Should return full price when surcharge is zero")
    void shouldReturnFullPriceWhenNoSurcharge() {
        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Test Material",
            "CATEGORY",
            Price.ofBRL(BigDecimal.valueOf(100)),
            BigDecimal.ZERO
        );

        var result = service.calculateFactoryPriceWithoutSurcharge(material);

        assertThat(result.value())
            .isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    @DisplayName("Should apply discount to net price")
    void shouldCalculateNetPriceWithDiscounts() {
        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Test Material",
            "CATEGORY",
            Price.ofBRL(BigDecimal.valueOf(100)),
            BigDecimal.ZERO // no surcharge
        );

        // Net price = price_without_surcharge * (1 - discount1 - discount2)
        var result = service.calculateNetPrice(
            material,
            BigDecimal.valueOf(10), // ZRA1: 10%
            BigDecimal.valueOf(10)  // ZRA2: 10%
        );

        // 100 * (1 - 0.20) = 80
        assertThat(result.value())
            .isEqualByComparingTo(BigDecimal.valueOf(80));
    }

    @Test
    @DisplayName("Should apply discount to price")
    void shouldApplyDiscount() {
        var price = Price.ofBRL(BigDecimal.valueOf(100));
        var discountPercentage = BigDecimal.valueOf(20);

        var discountedPrice = price.applyDiscount(discountPercentage);

        assertThat(discountedPrice.value())
            .isEqualByComparingTo(BigDecimal.valueOf(80));
    }

    @Test
    @DisplayName("Should preserve BRL currency after price calculation")
    void shouldPreserveCurrency() {
        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Test",
            "CAT",
            Price.ofBRL(BigDecimal.valueOf(100)),
            BigDecimal.TEN
        );

        var result = service.calculateFactoryPriceWithoutSurcharge(material);

        assertThat(result.currency()).isEqualTo("BRL");
    }
}
