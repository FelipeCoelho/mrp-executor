package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.port.ConsumptionRepository;
import com.oncoprod.mrp.domain.vo.Quantity;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.math.RoundingMode;

@ApplicationScoped
public class ConsumptionCalculationService {
    private final ConsumptionRepository consumptionRepository;

    public ConsumptionCalculationService(ConsumptionRepository consumptionRepository) {
        this.consumptionRepository = consumptionRepository;
    }

    // Cálculo 8.3.2: Consumo Médio Diário
    public BigDecimal calculateAverageDailyConsumption(BigDecimal monthlyDemand) {
        return monthlyDemand.divide(BigDecimal.valueOf(30), 4, RoundingMode.HALF_UP);
    }

    // Cálculo 8.3.4: Quantidade de Falta (forecast - demanda real)
    public Quantity calculateShortageQuantity(BigDecimal forecast, BigDecimal actualDemand) {
        var shortage = forecast.subtract(actualDemand);
        return shortage.signum() < 0 ? Quantity.zero() : new Quantity(shortage);
    }

    // Cálculo 8.3.6: Variação Forecast/Venda Real (%)
    public BigDecimal calculateForecastVariation(BigDecimal actualDemand, BigDecimal forecast) {
        if (forecast.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return actualDemand
            .divide(forecast, 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100))
            .setScale(2, RoundingMode.HALF_UP);
    }
}
