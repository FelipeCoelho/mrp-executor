package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock", uniqueConstraints = @UniqueConstraint(columnNames = {"material_id", "cd_id"}))
public class StockJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialJpaEntity material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cd_id", nullable = false)
    private DistributionCenterJpaEntity center;

    @Column(name = "free_stock", precision = 15, scale = 4)
    private BigDecimal freeStock;

    @Column(name = "quality_control_stock", precision = 15, scale = 4)
    private BigDecimal qualityControlStock;

    @Column(name = "consignment_balance", precision = 15, scale = 4)
    private BigDecimal consignmentBalance;

    @Column(name = "transit_balance", precision = 15, scale = 4)
    private BigDecimal transitBalance;

    @Column(name = "pending_delivery_balance", precision = 15, scale = 4)
    private BigDecimal pendingDeliveryBalance;

    @Column(name = "external_lead_time")
    private int externalLeadTime;

    @Column(name = "internal_lead_time")
    private int internalLeadTime;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public StockJpaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public MaterialJpaEntity getMaterial() { return material; }
    public void setMaterial(MaterialJpaEntity material) { this.material = material; }
    public DistributionCenterJpaEntity getCenter() { return center; }
    public void setCenter(DistributionCenterJpaEntity center) { this.center = center; }
    public BigDecimal getFreeStock() { return freeStock; }
    public void setFreeStock(BigDecimal freeStock) { this.freeStock = freeStock; }
    public BigDecimal getQualityControlStock() { return qualityControlStock; }
    public void setQualityControlStock(BigDecimal qualityControlStock) { this.qualityControlStock = qualityControlStock; }
    public BigDecimal getConsignmentBalance() { return consignmentBalance; }
    public void setConsignmentBalance(BigDecimal consignmentBalance) { this.consignmentBalance = consignmentBalance; }
    public BigDecimal getTransitBalance() { return transitBalance; }
    public void setTransitBalance(BigDecimal transitBalance) { this.transitBalance = transitBalance; }
    public BigDecimal getPendingDeliveryBalance() { return pendingDeliveryBalance; }
    public void setPendingDeliveryBalance(BigDecimal pendingDeliveryBalance) { this.pendingDeliveryBalance = pendingDeliveryBalance; }
    public int getExternalLeadTime() { return externalLeadTime; }
    public void setExternalLeadTime(int externalLeadTime) { this.externalLeadTime = externalLeadTime; }
    public int getInternalLeadTime() { return internalLeadTime; }
    public void setInternalLeadTime(int internalLeadTime) { this.internalLeadTime = internalLeadTime; }

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }
}
