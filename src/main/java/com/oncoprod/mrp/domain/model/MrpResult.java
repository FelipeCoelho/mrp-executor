package com.oncoprod.mrp.domain.model;

import com.oncoprod.mrp.domain.service.RiskLevel;
import com.oncoprod.mrp.domain.vo.Price;
import com.oncoprod.mrp.domain.vo.Quantity;

import java.time.LocalDate;

public class MrpResult {
    private final Long id;
    private final Material material;
    private final DistributionCenter center;
    private final Stock stock;
    private final Consumption consumption;
    private final LocalDate executionDate;
    private final Price netPrice;
    private final Quantity proposedQuantity;
    private final Premise premiseApplied;
    private final double daysProjectedStock;
    private final RiskLevel riskLevel30Days;
    private final RiskLevel riskLevel60Days;

    private MrpResult(Builder builder) {
        this.id = builder.id;
        this.material = builder.material;
        this.center = builder.center;
        this.stock = builder.stock;
        this.consumption = builder.consumption;
        this.executionDate = builder.executionDate;
        this.netPrice = builder.netPrice;
        this.proposedQuantity = builder.proposedQuantity;
        this.premiseApplied = builder.premiseApplied;
        this.daysProjectedStock = builder.daysProjectedStock;
        this.riskLevel30Days = builder.riskLevel30Days;
        this.riskLevel60Days = builder.riskLevel60Days;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Long id() { return id; }
    public Material material() { return material; }
    public DistributionCenter center() { return center; }
    public Stock stock() { return stock; }
    public Consumption consumption() { return consumption; }
    public LocalDate executionDate() { return executionDate; }
    public Price netPrice() { return netPrice; }
    public Quantity proposedQuantity() { return proposedQuantity; }
    public Premise premiseApplied() { return premiseApplied; }
    public double daysProjectedStock() { return daysProjectedStock; }
    public RiskLevel riskLevel30Days() { return riskLevel30Days; }
    public RiskLevel riskLevel60Days() { return riskLevel60Days; }

    public static class Builder {
        private Long id;
        private Material material;
        private DistributionCenter center;
        private Stock stock;
        private Consumption consumption;
        private LocalDate executionDate;
        private Price netPrice;
        private Quantity proposedQuantity;
        private Premise premiseApplied;
        private double daysProjectedStock;
        private RiskLevel riskLevel30Days;
        private RiskLevel riskLevel60Days;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder material(Material material) { this.material = material; return this; }
        public Builder center(DistributionCenter center) { this.center = center; return this; }
        public Builder stock(Stock stock) { this.stock = stock; return this; }
        public Builder consumption(Consumption consumption) { this.consumption = consumption; return this; }
        public Builder executionDate(LocalDate executionDate) { this.executionDate = executionDate; return this; }
        public Builder netPrice(Price netPrice) { this.netPrice = netPrice; return this; }
        public Builder proposedQuantity(Quantity proposedQuantity) { this.proposedQuantity = proposedQuantity; return this; }
        public Builder premiseApplied(Premise premiseApplied) { this.premiseApplied = premiseApplied; return this; }
        public Builder daysProjectedStock(double daysProjectedStock) { this.daysProjectedStock = daysProjectedStock; return this; }
        public Builder riskLevel30Days(RiskLevel riskLevel30Days) { this.riskLevel30Days = riskLevel30Days; return this; }
        public Builder riskLevel60Days(RiskLevel riskLevel60Days) { this.riskLevel60Days = riskLevel60Days; return this; }

        public MrpResult build() {
            return new MrpResult(this);
        }
    }
}
