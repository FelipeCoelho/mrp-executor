package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "premise")
public class PremiseJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "days_of_stock", nullable = false)
    private int daysOfStock;

    @Column(name = "maximum_stock_quantity", precision = 15, scale = 4)
    private BigDecimal maximumStockQuantity;

    @Column(name = "material_code", length = 20)
    private String materialCode;

    @Column(name = "center_code", length = 20)
    private String centerCode;

    @Column(length = 50)
    private String category;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public PremiseJpaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getDaysOfStock() { return daysOfStock; }
    public void setDaysOfStock(int daysOfStock) { this.daysOfStock = daysOfStock; }
    public BigDecimal getMaximumStockQuantity() { return maximumStockQuantity; }
    public void setMaximumStockQuantity(BigDecimal maximumStockQuantity) { this.maximumStockQuantity = maximumStockQuantity; }
    public String getMaterialCode() { return materialCode; }
    public void setMaterialCode(String materialCode) { this.materialCode = materialCode; }
    public String getCenterCode() { return centerCode; }
    public void setCenterCode(String centerCode) { this.centerCode = centerCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); }
}
