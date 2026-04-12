package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record ConsumptionDto(
    BigDecimal monthlyDemand,
    BigDecimal forecast,
    BigDecimal averageDailyConsumption
) {}
