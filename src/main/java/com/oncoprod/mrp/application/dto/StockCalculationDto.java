package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record StockCalculationDto(
    double daysProjectedStock,
    BigDecimal projectedStockQuantity,
    String riskLevel
) {}
