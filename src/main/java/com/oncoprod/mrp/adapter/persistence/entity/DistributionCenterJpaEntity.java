package com.oncoprod.mrp.adapter.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "distribution_center")
public class DistributionCenterJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false)
    private String description;

    @Column(length = 18)
    private String cnpj;

    @Column(name = "is_pulmonary_center")
    private boolean isPulmonaryCenter;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public DistributionCenterJpaEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }
    public boolean isPulmonaryCenter() { return isPulmonaryCenter; }
    public void setPulmonaryCenter(boolean pulmonaryCenter) { isPulmonaryCenter = pulmonaryCenter; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
