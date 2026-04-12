package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record MaterialDto(
    String code,
    String description,
    String category,
    BigDecimal factoryPrice,
    BigDecimal surcharge,
    boolean active
) {}
