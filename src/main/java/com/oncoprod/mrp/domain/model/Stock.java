package com.oncoprod.mrp.domain.model;

import com.oncoprod.mrp.domain.vo.Quantity;

public class Stock {
    private final Long id;
    private final Material material;
    private final DistributionCenter center;
    private final Quantity freeStock;
    private final Quantity qualityControlStock;
    private final Quantity consignmentBalance;
    private final Quantity transitBalance;
    private final Quantity pendingDeliveryBalance;
    private final int externalLeadTime;
    private final int internalLeadTime;

    private Stock(
        Long id,
        Material material,
        DistributionCenter center,
        Quantity freeStock,
        Quantity qualityControlStock,
        Quantity consignmentBalance,
        Quantity transitBalance,
        Quantity pendingDeliveryBalance,
        int externalLeadTime,
        int internalLeadTime
    ) {
        this.id = id;
        this.material = material;
        this.center = center;
        this.freeStock = freeStock;
        this.qualityControlStock = qualityControlStock;
        this.consignmentBalance = consignmentBalance;
        this.transitBalance = transitBalance;
        this.pendingDeliveryBalance = pendingDeliveryBalance;
        this.externalLeadTime = externalLeadTime;
        this.internalLeadTime = internalLeadTime;
    }

    public static Stock create(
        Material material,
        DistributionCenter center,
        Quantity freeStock,
        Quantity qualityControlStock
    ) {
        return new Stock(null, material, center, freeStock, qualityControlStock,
            Quantity.zero(), Quantity.zero(), Quantity.zero(), 0, 0);
    }

    public static Stock restore(
        Long id,
        Material material,
        DistributionCenter center,
        Quantity freeStock,
        Quantity qualityControlStock,
        Quantity consignmentBalance,
        Quantity transitBalance,
        Quantity pendingDeliveryBalance,
        int externalLeadTime,
        int internalLeadTime
    ) {
        return new Stock(id, material, center, freeStock, qualityControlStock,
            consignmentBalance, transitBalance, pendingDeliveryBalance,
            externalLeadTime, internalLeadTime);
    }

    // Cálculo 8.2.5: Estoque Total Livre
    public Quantity totalFreeStock() {
        return freeStock.add(qualityControlStock).add(consignmentBalance);
    }

    // Cálculo 8.2.6: Estoque Total
    public Quantity totalStock() {
        return freeStock.add(qualityControlStock).add(consignmentBalance)
            .add(transitBalance).add(pendingDeliveryBalance);
    }

    // Cálculo 8.2.23: Lead Time Total
    public int totalLeadTime() {
        return externalLeadTime + internalLeadTime;
    }

    public Long id() { return id; }
    public Material material() { return material; }
    public DistributionCenter center() { return center; }
    public Quantity freeStock() { return freeStock; }
    public Quantity qualityControlStock() { return qualityControlStock; }
    public Quantity consignmentBalance() { return consignmentBalance; }
    public Quantity transitBalance() { return transitBalance; }
    public Quantity pendingDeliveryBalance() { return pendingDeliveryBalance; }
    public int externalLeadTime() { return externalLeadTime; }
    public int internalLeadTime() { return internalLeadTime; }
}
