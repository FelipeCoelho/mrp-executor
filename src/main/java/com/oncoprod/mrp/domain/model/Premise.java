package com.oncoprod.mrp.domain.model;

import com.oncoprod.mrp.domain.vo.Quantity;

public class Premise {
    private final Long id;
    private final String name;
    private final int daysOfStock;
    private final Quantity maximumStockQuantity;
    private final String materialCode;
    private final String centerCode;
    private final String category;

    private Premise(
        Long id,
        String name,
        int daysOfStock,
        Quantity maximumStockQuantity,
        String materialCode,
        String centerCode,
        String category
    ) {
        this.id = id;
        this.name = name;
        this.daysOfStock = daysOfStock;
        this.maximumStockQuantity = maximumStockQuantity;
        this.materialCode = materialCode;
        this.centerCode = centerCode;
        this.category = category;
    }

    public static Premise create(
        String name,
        int daysOfStock,
        Quantity maximumStockQuantity
    ) {
        return new Premise(null, name, daysOfStock, maximumStockQuantity, null, null, null);
    }

    public static Premise restore(
        Long id,
        String name,
        int daysOfStock,
        Quantity maximumStockQuantity,
        String materialCode,
        String centerCode,
        String category
    ) {
        return new Premise(id, name, daysOfStock, maximumStockQuantity, materialCode, centerCode, category);
    }

    public Long id() { return id; }
    public String name() { return name; }
    public int daysOfStock() { return daysOfStock; }
    public Quantity maximumStockQuantity() { return maximumStockQuantity; }
    public String materialCode() { return materialCode; }
    public String centerCode() { return centerCode; }
    public String category() { return category; }
}
