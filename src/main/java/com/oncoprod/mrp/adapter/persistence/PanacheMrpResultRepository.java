package com.oncoprod.mrp.adapter.persistence;

import com.oncoprod.mrp.adapter.persistence.entity.MrpResultJpaEntity;
import com.oncoprod.mrp.domain.model.*;
import com.oncoprod.mrp.domain.port.MrpResultPersistence;
import com.oncoprod.mrp.domain.service.RiskLevel;
import com.oncoprod.mrp.domain.vo.*;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheMrpResultRepository implements PanacheRepository<MrpResultJpaEntity>, MrpResultPersistence {

    @Inject
    PanacheMaterialRepository materialRepo;

    @Inject
    PanacheDistributionCenterRepository centerRepo;

    @Inject
    PanachePremiseRepository premiseRepo;

    @Inject
    PanacheStockRepository stockRepo;

    @Inject
    PanacheConsumptionRepository consumptionRepo;

    @Override
    public void save(MrpResult result) {
        persist(toEntity(result));
    }

    @Override
    public void saveAll(List<MrpResult> results) {
        var entities = results.stream().map(this::toEntity).toList();
        persist(entities);
    }

    @Override
    public void deleteByExecutionDateBefore(LocalDate date) {
        delete("executionDate < ?1", date);
    }

    @Override
    public Optional<MrpResult> findByMaterialCenterAndDate(
        Material material, DistributionCenter center, LocalDate date
    ) {
        return find("material.code = ?1 and center.code = ?2 and executionDate = ?3",
            material.code().value(), center.code().value(), date)
            .firstResultOptional()
            .map(this::toDomain);
    }

    @Override
    public List<MrpResult> findPaginated(
        Optional<LocalDate> executionDate, Optional<String> materialCode, int page, int pageSize
    ) {
        var query = buildQuery(executionDate, materialCode);
        var params = buildParams(executionDate, materialCode);

        return find(query, Sort.descending("executionDate"), params)
            .page(page - 1, pageSize)
            .stream()
            .map(this::toDomain)
            .toList();
    }

    @Override
    public long count(Optional<LocalDate> executionDate, Optional<String> materialCode) {
        var query = buildQuery(executionDate, materialCode);
        var params = buildParams(executionDate, materialCode);
        return count(query, params);
    }

    private String buildQuery(Optional<LocalDate> executionDate, Optional<String> materialCode) {
        var conditions = new ArrayList<String>();
        if (executionDate.isPresent()) conditions.add("executionDate = :executionDate");
        if (materialCode.isPresent()) conditions.add("material.code = :materialCode");
        return conditions.isEmpty() ? "" : String.join(" and ", conditions);
    }

    private Parameters buildParams(Optional<LocalDate> executionDate, Optional<String> materialCode) {
        var params = new Parameters();
        executionDate.ifPresent(d -> params.and("executionDate", d));
        materialCode.ifPresent(c -> params.and("materialCode", c));
        return params;
    }

    private MrpResultJpaEntity toEntity(MrpResult result) {
        var entity = new MrpResultJpaEntity();
        entity.setExecutionDate(result.executionDate());
        entity.setMaterial(materialRepo.findEntityByCode(result.material().code().value()));
        entity.setCenter(centerRepo.findEntityByCode(result.center().code().value()));
        entity.setNetPrice(result.netPrice().value());
        entity.setProposedQuantity(result.proposedQuantity().amount());
        if (result.premiseApplied() != null && result.premiseApplied().id() != null) {
            entity.setPremise(premiseRepo.findEntityById(result.premiseApplied().id()));
        }
        entity.setDaysProjectedStock(BigDecimal.valueOf(result.daysProjectedStock()));
        entity.setRiskLevel30Days(result.riskLevel30Days().name());
        entity.setRiskLevel60Days(result.riskLevel60Days().name());
        return entity;
    }

    private MrpResult toDomain(MrpResultJpaEntity entity) {
        var materialEntity = entity.getMaterial();
        var material = Material.restore(
            materialEntity.getId(),
            MaterialCode.of(materialEntity.getCode()),
            materialEntity.getDescription(),
            materialEntity.getCategory(),
            Price.ofBRL(materialEntity.getFactoryPrice()),
            materialEntity.getSurcharge(),
            materialEntity.isActive()
        );

        var centerEntity = entity.getCenter();
        var center = DistributionCenter.restore(
            centerEntity.getId(),
            CenterCode.of(centerEntity.getCode()),
            centerEntity.getDescription(),
            centerEntity.getCnpj(),
            centerEntity.isPulmonaryCenter()
        );

        // Load stock and consumption for this material+center
        var stock = stockRepo.findByMaterialAndCenter(material, center).orElse(null);
        var consumption = consumptionRepo.findByMaterialAndCenter(material, center).orElse(null);

        Premise premise = null;
        if (entity.getPremise() != null) {
            var p = entity.getPremise();
            premise = Premise.restore(
                p.getId(), p.getName(), p.getDaysOfStock(),
                Quantity.of(p.getMaximumStockQuantity()),
                p.getMaterialCode(), p.getCenterCode(), p.getCategory()
            );
        }

        return MrpResult.builder()
            .id(entity.getId())
            .material(material)
            .center(center)
            .stock(stock)
            .consumption(consumption)
            .executionDate(entity.getExecutionDate())
            .netPrice(Price.ofBRL(entity.getNetPrice()))
            .proposedQuantity(Quantity.of(entity.getProposedQuantity()))
            .premiseApplied(premise)
            .daysProjectedStock(entity.getDaysProjectedStock().doubleValue())
            .riskLevel30Days(RiskLevel.valueOf(entity.getRiskLevel30Days()))
            .riskLevel60Days(RiskLevel.valueOf(entity.getRiskLevel60Days()))
            .build();
    }
}
