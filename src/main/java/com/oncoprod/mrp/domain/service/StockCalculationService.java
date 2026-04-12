package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.model.Premise;
import com.oncoprod.mrp.domain.model.Stock;
import com.oncoprod.mrp.domain.port.ConsumptionRepository;
import com.oncoprod.mrp.domain.port.PremiseRepository;
import com.oncoprod.mrp.domain.port.StockRepository;
import com.oncoprod.mrp.domain.vo.Quantity;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class StockCalculationService {
    private final StockRepository stockRepository;
    private final ConsumptionRepository consumptionRepository;
    private final PremiseRepository premiseRepository;

    public StockCalculationService(
        StockRepository stockRepository,
        ConsumptionRepository consumptionRepository,
        PremiseRepository premiseRepository
    ) {
        this.stockRepository = stockRepository;
        this.consumptionRepository = consumptionRepository;
        this.premiseRepository = premiseRepository;
    }

    // Cálculo 8.2.9: Dias de Estoque Livre
    public double calculateDaysFreeStock(Stock stock, BigDecimal dailyForecast) {
        if (dailyForecast.signum() == 0) {
            return 0;
        }
        Quantity totalFree = stock.freeStock().add(stock.qualityControlStock());
        return totalFree.amount()
            .divide(dailyForecast, 2, RoundingMode.HALF_UP)
            .doubleValue();
    }

    // Cálculo 8.2.3: Quantidade a Repor (sem Consignado)
    public Quantity calculateReplenishmentQuantityWithoutConsignment(
        Stock stock,
        BigDecimal monthlyForecast,
        Premise premise
    ) {
        int daysToStock = premise.daysOfStock();
        var forecastForPeriod = monthlyForecast
            .multiply(BigDecimal.valueOf(daysToStock + 30))
            .divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP);

        Quantity requiredQuantity = new Quantity(forecastForPeriod);
        Quantity currentStock = stock.totalFreeStock();
        var replenishment = requiredQuantity.subtract(currentStock);

        if (replenishment.isGreaterThan(premise.maximumStockQuantity())) {
            return Quantity.zero();
        }

        return replenishment;
    }

    // Cálculo 8.2.12: Estoque Projetado (sem Consignado)
    public Quantity calculateProjectedStockWithoutConsignment(
        Stock stock,
        Quantity replenishmentQuantity,
        Quantity shortageQuantity
    ) {
        return stock.totalStock()
            .add(stock.pendingDeliveryBalance())
            .add(replenishmentQuantity)
            .subtract(shortageQuantity);
    }

    // Cálculo 8.2.21: Risco de Falta em 30 dias
    public RiskLevel calculateStockRisk30Days(double daysProjectedStock) {
        return daysProjectedStock < 30 ? RiskLevel.HIGH : RiskLevel.LOW;
    }

    // Cálculo 8.2.22: Risco de Falta em 60 dias
    public RiskLevel calculateStockRisk60Days(double daysProjectedStock) {
        return daysProjectedStock < 60 ? RiskLevel.HIGH : RiskLevel.LOW;
    }
}
