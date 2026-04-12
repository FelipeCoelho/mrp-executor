package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.StockJpaEntity;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.Stock;
import com.oncoprod.mrp.domain.port.StockRepository;
import com.oncoprod.mrp.domain.vo.CenterCode;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import com.oncoprod.mrp.domain.vo.Quantity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheStockRepository implements PanacheRepository<StockJpaEntity>, StockRepository {

    @Override
    public Optional<Stock> findByMaterialAndCenter(Material material, DistributionCenter center) {
        return find("material.code = ?1 and center.code = ?2",
            material.code().value(), center.code().value())
            .firstResultOptional()
            .map(this::toDomain);
    }

    @Override
    public List<Stock> findByMaterial(Material material) {
        return find("material.code", material.code().value())
            .stream().map(this::toDomain).toList();
    }

    @Override
    public List<Stock> findByCenter(DistributionCenter center) {
        return find("center.code", center.code().value())
            .stream().map(this::toDomain).toList();
    }

    private Stock toDomain(StockJpaEntity entity) {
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

        return Stock.restore(
            entity.getId(),
            material,
            center,
            Quantity.of(entity.getFreeStock()),
            Quantity.of(entity.getQualityControlStock()),
            Quantity.of(entity.getConsignmentBalance()),
            Quantity.of(entity.getTransitBalance()),
            Quantity.of(entity.getPendingDeliveryBalance()),
            entity.getExternalLeadTime(),
            entity.getInternalLeadTime()
        );
    }
}
