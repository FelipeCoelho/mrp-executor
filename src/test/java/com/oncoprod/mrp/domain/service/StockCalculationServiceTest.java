package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.Stock;
import com.oncoprod.mrp.domain.port.ConsumptionRepository;
import com.oncoprod.mrp.domain.port.PremiseRepository;
import com.oncoprod.mrp.domain.port.StockRepository;
import com.oncoprod.mrp.domain.vo.CenterCode;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import com.oncoprod.mrp.domain.vo.Quantity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Stock Calculation Service Tests")
class StockCalculationServiceTest {

    private StockCalculationService service;

    @Mock
    private StockRepository stockRepository;

    @Mock
    private ConsumptionRepository consumptionRepository;

    @Mock
    private PremiseRepository premiseRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new StockCalculationService(
            stockRepository,
            consumptionRepository,
            premiseRepository
        );
    }

    @Test
    @DisplayName("Should calculate days of free stock correctly")
    void shouldCalculateDaysFreeStock() {
        var material = Material.create(
            MaterialCode.of("MAT001"),
            "Material Test",
            "CATEGORY",
            Price.ofBRL(BigDecimal.TEN),
            BigDecimal.ZERO
        );

        var center = DistributionCenter.create(
            CenterCode.of("DF22"),
            "Brasilia",
            "12345678000123"
        );

        var stock = Stock.create(
            material,
            center,
            Quantity.of(BigDecimal.valueOf(300)),
            Quantity.of(BigDecimal.valueOf(50))
        );

        var dailyForecast = BigDecimal.TEN;

        var result = service.calculateDaysFreeStock(stock, dailyForecast);

        assertThat(result)
            .isGreaterThan(0)
            .isCloseTo(35.0, offset(1.0));
    }

    @Test
    @DisplayName("Should return zero when forecast is zero")
    void shouldReturnZeroWhenForecastIsZero() {
        var stock = Stock.create(
            mock(Material.class),
            mock(DistributionCenter.class),
            Quantity.of(BigDecimal.TEN),
            Quantity.zero()
        );

        var result = service.calculateDaysFreeStock(stock, BigDecimal.ZERO);

        assertThat(result).isZero();
    }

    @Test
    @DisplayName("Should calculate HIGH risk when days < 30")
    void shouldCalculateHighRisk30Days() {
        var result = service.calculateStockRisk30Days(25.0);
        assertThat(result).isEqualTo(RiskLevel.HIGH);
    }

    @Test
    @DisplayName("Should calculate LOW risk when days >= 30")
    void shouldCalculateLowRisk30Days() {
        var result = service.calculateStockRisk30Days(45.0);
        assertThat(result).isEqualTo(RiskLevel.LOW);
    }

    @Test
    @DisplayName("Should calculate HIGH risk for 60 days when days < 60")
    void shouldCalculateHighRisk60Days() {
        var result = service.calculateStockRisk60Days(45.0);
        assertThat(result).isEqualTo(RiskLevel.HIGH);
    }

    @Test
    @DisplayName("Should calculate LOW risk for 60 days when days >= 60")
    void shouldCalculateLowRisk60Days() {
        var result = service.calculateStockRisk60Days(65.0);
        assertThat(result).isEqualTo(RiskLevel.LOW);
    }

    @Test
    @DisplayName("Should calculate projected stock without consignment")
    void shouldCalculateProjectedStock() {
        var material = Material.create(
            MaterialCode.of("MAT001"), "Test", "CAT",
            Price.ofBRL(BigDecimal.TEN), BigDecimal.ZERO
        );
        var center = DistributionCenter.create(
            CenterCode.of("ES21"), "Espirito Santo", "12345678000199"
        );
        var stock = Stock.create(
            material, center,
            Quantity.of(BigDecimal.valueOf(100)),
            Quantity.of(BigDecimal.valueOf(50))
        );

        var replenishment = Quantity.of(BigDecimal.valueOf(200));
        var shortage = Quantity.zero();

        var result = service.calculateProjectedStockWithoutConsignment(stock, replenishment, shortage);

        // totalStock = 100 + 50 + 0 + 0 + 0 = 150; + pendingDelivery(0) + replenishment(200) - shortage(0) = 350
        assertThat(result.amount()).isEqualByComparingTo(BigDecimal.valueOf(350));
    }
}
