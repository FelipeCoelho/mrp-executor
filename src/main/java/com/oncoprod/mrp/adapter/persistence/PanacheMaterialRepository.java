package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.MaterialJpaEntity;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.vo.MaterialCode;
import com.oncoprod.mrp.domain.vo.Price;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheMaterialRepository implements PanacheRepository<MaterialJpaEntity>, MaterialRepository {

    @Override
    public Optional<Material> findByCode(MaterialCode code) {
        return find("code", code.value()).firstResultOptional().map(this::toDomain);
    }

    @Override
    public Optional<Material> findDomainById(Long id) {
        return findByIdOptional(id).map(this::toDomain);
    }

    @Override
    public List<Material> findByCategory(String category) {
        return find("category", category).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Material> findActive() {
        return find("active", true).stream().map(this::toDomain).toList();
    }

    @Override
    public void save(Material material) {
        var entity = toEntity(material);
        persist(entity);
    }

    MaterialJpaEntity findEntityByCode(String code) {
        return find("code", code).firstResult();
    }

    private Material toDomain(MaterialJpaEntity entity) {
        return Material.restore(
            entity.getId(),
            MaterialCode.of(entity.getCode()),
            entity.getDescription(),
            entity.getCategory(),
            Price.ofBRL(entity.getFactoryPrice()),
            entity.getSurcharge(),
            entity.isActive()
        );
    }

    private MaterialJpaEntity toEntity(Material material) {
        var entity = new MaterialJpaEntity();
        entity.setCode(material.code().value());
        entity.setDescription(material.description());
        entity.setCategory(material.category());
        entity.setFactoryPrice(material.factoryPrice().value());
        entity.setSurcharge(material.surcharge());
        entity.setActive(material.isActive());
        return entity;
    }
}
