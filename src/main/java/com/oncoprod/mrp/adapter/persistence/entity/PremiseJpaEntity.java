package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "premise")
@Getter
@Setter
@NoArgsConstructor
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

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
