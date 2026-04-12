package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mrp_result")
@Getter
@Setter
@NoArgsConstructor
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

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
