package com.oncoprod.mrp.domain.model;

import java.math.BigDecimal;

public class Consumption {
    private final Long id;
    private final Material material;
    private final DistributionCenter center;
    private final BigDecimal monthlyDemand;
    private final BigDecimal forecast;

    private Consumption(
        Long id,
        Material material,
        DistributionCenter center,
        BigDecimal monthlyDemand,
        BigDecimal forecast
    ) {
        this.id = id;
        this.material = material;
        this.center = center;
        this.monthlyDemand = monthlyDemand;
        this.forecast = forecast;
    }

    public static Consumption create(
        Material material,
        DistributionCenter center,
        BigDecimal monthlyDemand,
        BigDecimal forecast
    ) {
        return new Consumption(null, material, center, monthlyDemand, forecast);
    }

    public static Consumption restore(
        Long id,
        Material material,
        DistributionCenter center,
        BigDecimal monthlyDemand,
        BigDecimal forecast
    ) {
        return new Consumption(id, material, center, monthlyDemand, forecast);
    }

    public Long id() { return id; }
    public Material material() { return material; }
    public DistributionCenter center() { return center; }
    public BigDecimal monthlyDemand() { return monthlyDemand; }
    public BigDecimal forecast() { return forecast; }
}
