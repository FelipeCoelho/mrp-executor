package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "consumption", uniqueConstraints = @UniqueConstraint(columnNames = {"material_id", "cd_id"}))
public class ConsumptionJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialJpaEntity material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cd_id", nullable = false)
    private DistributionCenterJpaEntity center;

    @Column(name = "monthly_demand", precision = 15, scale = 4)
    private BigDecimal monthlyDemand;

    @Column(precision = 15, scale = 4)
    private BigDecimal forecast;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public ConsumptionJpaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public MaterialJpaEntity getMaterial() { return material; }
    public void setMaterial(MaterialJpaEntity material) { this.material = material; }
    public DistributionCenterJpaEntity getCenter() { return center; }
    public void setCenter(DistributionCenterJpaEntity center) { this.center = center; }
    public BigDecimal getMonthlyDemand() { return monthlyDemand; }
    public void setMonthlyDemand(BigDecimal monthlyDemand) { this.monthlyDemand = monthlyDemand; }
    public BigDecimal getForecast() { return forecast; }
    public void setForecast(BigDecimal forecast) { this.forecast = forecast; }

    @PrePersist
    void prePersist() { createdAt = LocalDateTime.now(); updatedAt = LocalDateTime.now(); }

    @PreUpdate
    void preUpdate() { updatedAt = LocalDateTime.now(); }
}
