package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record PriceCalculationDto(
    BigDecimal priceWithoutSurcharge,
    BigDecimal netPrice
) {}
