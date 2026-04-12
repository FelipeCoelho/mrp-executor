package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record MrpResultResponse(
    MaterialDto material,
    DistributionCenterDto center,
    StockDto stock,
    ConsumptionDto consumption,
    PriceCalculationDto prices,
    StockCalculationDto stockCalculations,
    ConsumptionCalculationDto consumptionCalculations,
    BigDecimal proposedQuantity,
    String premiseApplied,
    double percentageCenter,
    String riskLevel30Days,
    String riskLevel60Days
) {}
