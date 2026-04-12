package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "consumption", uniqueConstraints = @UniqueConstraint(columnNames = {"material_id", "cd_id"}))
@Getter
@Setter
@NoArgsConstructor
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
