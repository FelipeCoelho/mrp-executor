package com.oncoprod.mrp.application.dto;

import java.math.BigDecimal;

public record StockDto(
    BigDecimal freeStock,
    BigDecimal qualityControlStock,
    BigDecimal consignmentBalance,
    BigDecimal totalStock,
    BigDecimal totalFreeStock,
    double daysFreeStock
) {}
