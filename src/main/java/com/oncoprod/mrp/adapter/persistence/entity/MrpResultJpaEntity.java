package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mrp_result")
public class MrpResultJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "execution_date", nullable = false)
    private LocalDate executionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialJpaEntity material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cd_id", nullable = false)
    private DistributionCenterJpaEntity center;

    @Column(name = "net_price", precision = 15, scale = 4)
    private BigDecimal netPrice;

    @Column(name = "proposed_quantity", precision = 15, scale = 4)
    private BigDecimal proposedQuantity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "premise_id")
    private PremiseJpaEntity premise;

    @Column(name = "days_projected_stock", precision = 10, scale = 2)
    private BigDecimal daysProjectedStock;

    @Column(name = "risk_level_30_days", length = 20)
    private String riskLevel30Days;

    @Column(name = "risk_level_60_days", length = 20)
    private String riskLevel60Days;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public MrpResultJpaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getExecutionDate() { return executionDate; }
    public void setExecutionDate(LocalDate executionDate) { this.executionDate = executionDate; }
    public MaterialJpaEntity getMaterial() { return material; }
    public void setMaterial(MaterialJpaEntity material) { this.material = material; }
    public DistributionCenterJpaEntity getCenter() { return center; }
    public void setCenter(DistributionCenterJpaEntity center) { this.center = center; }
    public BigDecimal getNetPrice() { return netPrice; }
    public void setNetPrice(BigDecimal netPrice) { this.netPrice = netPrice; }
    public BigDecimal getProposedQuantity() { return proposedQuantity; }
    public void setProposedQuantity(BigDecimal proposedQuantity) { this.proposedQuantity = proposedQuantity; }
    public PremiseJpaEntity getPremise() { return premise; }
    public void setPremise(PremiseJpaEntity premise) { this.premise = premise; }
    public BigDecimal getDaysProjectedStock() { return daysProjectedStock; }
    public void setDaysProjectedStock(BigDecimal daysProjectedStock) { this.daysProjectedStock = daysProjectedStock; }
    public String getRiskLevel30Days() { return riskLevel30Days; }
    public void setRiskLevel30Days(String riskLevel30Days) { this.riskLevel30Days = riskLevel30Days; }
    public String getRiskLevel60Days() { return riskLevel60Days; }
    public void setRiskLevel60Days(String riskLevel60Days) { this.riskLevel60Days = riskLevel60Days; }

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }
}
