package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.ConsumptionJpaEntity;
import com.oncoprod.mrp.domain.model.Consumption;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.ConsumptionRepository;
import com.oncoprod.mrp.domain.vo.CenterCode;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheConsumptionRepository implements PanacheRepository<ConsumptionJpaEntity>, ConsumptionRepository {

    @Override
    public Optional<Consumption> findByMaterialAndCenter(Material material, DistributionCenter center) {
        return find("material.code = ?1 and center.code = ?2",
            material.code().value(), center.code().value())
            .firstResultOptional()
            .map(this::toDomain);
    }

    @Override
    public List<Consumption> findByMaterial(Material material) {
        return find("material.code", material.code().value())
            .stream().map(this::toDomain).toList();
    }

    private Consumption toDomain(ConsumptionJpaEntity entity) {
        var material = Material.restore(
            entity.getMaterial().getId(),
            MaterialCode.of(entity.getMaterial().getCode()),
            entity.getMaterial().getDescription(),
            entity.getMaterial().getCategory(),
            Price.ofBRL(entity.getMaterial().getFactoryPrice()),
            entity.getMaterial().getSurcharge(),
            entity.getMaterial().isActive()
        );

        var center = DistributionCenter.restore(
            entity.getCenter().getId(),
            CenterCode.of(entity.getCenter().getCode()),
            entity.getCenter().getDescription(),
            entity.getCenter().getCnpj(),
            entity.getCenter().isPulmonaryCenter()
        );

        return Consumption.restore(
            entity.getId(),
            material,
            center,
            entity.getMonthlyDemand(),
            entity.getForecast()
        );
    }
}
