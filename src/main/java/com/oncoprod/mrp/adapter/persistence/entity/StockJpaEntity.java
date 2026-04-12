package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock", uniqueConstraints = @UniqueConstraint(columnNames = {"material_id", "cd_id"}))
@Getter
@Setter
@NoArgsConstructor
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
