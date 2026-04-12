package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.PremiseJpaEntity;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.Premise;
import com.oncoprod.mrp.domain.port.PremiseRepository;
import com.oncoprod.mrp.domain.vo.Quantity;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanachePremiseRepository implements PanacheRepository<PremiseJpaEntity>, PremiseRepository {

    @Override
    public Optional<Premise> findHighestPrecedencePremise(Material material, DistributionCenter center) {
        // Precedence: material+center specific > material specific > category > general
        return find("materialCode = ?1 and centerCode = ?2",
            material.code().value(), center.code().value())
            .firstResultOptional()
            .or(() -> find("materialCode = ?1 and centerCode is null",
                material.code().value()).firstResultOptional())
            .or(() -> find("category = ?1 and materialCode is null and centerCode is null",
                material.category()).firstResultOptional())
            .or(() -> find("materialCode is null and centerCode is null and category is null")
                .firstResultOptional())
            .map(this::toDomain);
    }

    @Override
    public List<Premise> findByCategory(String category) {
        return find("category", category).stream().map(this::toDomain).toList();
    }

    PremiseJpaEntity findEntityById(Long id) {
        return findById(id);
    }

    private Premise toDomain(PremiseJpaEntity entity) {
        return Premise.restore(
            entity.getId(),
            entity.getName(),
            entity.getDaysOfStock(),
            Quantity.of(entity.getMaximumStockQuantity()),
            entity.getMaterialCode(),
            entity.getCenterCode(),
            entity.getCategory()
        );
    }
}
