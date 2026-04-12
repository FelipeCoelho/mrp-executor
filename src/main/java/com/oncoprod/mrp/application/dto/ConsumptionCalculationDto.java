package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record ConsumptionCalculationDto(
    BigDecimal shortageQuantity,
    BigDecimal forecastVariation
) {}
