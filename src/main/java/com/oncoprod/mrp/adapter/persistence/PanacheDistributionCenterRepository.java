package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.DistributionCenterJpaEntity;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.port.DistributionCenterRepository;
import com.oncoprod.mrp.domain.vo.CenterCode;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheDistributionCenterRepository implements PanacheRepository<DistributionCenterJpaEntity>, DistributionCenterRepository {

    @Override
    public Optional<DistributionCenter> findByCode(CenterCode code) {
        return find("code", code.value()).firstResultOptional().map(this::toDomain);
    }

    @Override
    public Optional<DistributionCenter> findDomainById(Long id) {
        return findByIdOptional(id).map(this::toDomain);
    }

    @Override
    public List<DistributionCenter> findAllCenters() {
        return listAll().stream().map(this::toDomain).toList();
    }

    @Override
    public void save(DistributionCenter center) {
        persist(toEntity(center));
    }

    DistributionCenterJpaEntity findEntityByCode(String code) {
        return find("code", code).firstResult();
    }

    private DistributionCenter toDomain(DistributionCenterJpaEntity entity) {
        return DistributionCenter.restore(
            entity.getId(),
            CenterCode.of(entity.getCode()),
            entity.getDescription(),
            entity.getCnpj(),
            entity.isPulmonaryCenter()
        );
    }

    private DistributionCenterJpaEntity toEntity(DistributionCenter center) {
        var entity = new DistributionCenterJpaEntity();
        entity.setCode(center.code().value());
        entity.setDescription(center.description());
        entity.setCnpj(center.cnpj());
        entity.setPulmonaryCenter(center.isPulmonaryCenter());
        return entity;
    }
}
