package com.oncoprod.mrp.application.mapper;

import com.oncoprod.mrp.application.dto.*;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.MrpResult;
import com.oncoprod.mrp.domain.model.Stock;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;

@ApplicationScoped
public class MrpResultMapper {

    public MrpResultResponse toResponse(MrpResult result) {
        return new MrpResultResponse(
            toMaterialDto(result.material()),
            toDistributionCenterDto(result.center()),
            toStockDto(result.stock()),
            toConsumptionDto(result.consumption()),
            toPriceCalculationsDto(result),
            toStockCalculationsDto(result),
            toConsumptionCalculationsDto(),
            result.proposedQuantity().amount(),
            result.premiseApplied().name(),
            0.0,
            result.riskLevel30Days().label(),
            result.riskLevel60Days().label()
        );
    }

    private MaterialDto toMaterialDto(Material material) {
        return new MaterialDto(
            material.code().toString(),
            material.description(),
            material.category(),
            material.factoryPrice().value(),
            material.surcharge(),
            material.isActive()
        );
    }

    private DistributionCenterDto toDistributionCenterDto(DistributionCenter center) {
        return new DistributionCenterDto(
            center.code().toString(),
            center.description(),
            center.cnpj(),
            center.isPulmonaryCenter()
        );
    }

    private StockDto toStockDto(Stock stock) {
        return new StockDto(
            stock.freeStock().amount(),
            stock.qualityControlStock().amount(),
            stock.consignmentBalance().amount(),
            stock.totalStock().amount(),
            stock.totalFreeStock().amount(),
            0.0
        );
    }

    private ConsumptionDto toConsumptionDto(com.oncoprod.mrp.domain.model.Consumption consumption) {
        return new ConsumptionDto(
            consumption.monthlyDemand(),
            consumption.forecast(),
            BigDecimal.ZERO
        );
    }

    private PriceCalculationDto toPriceCalculationsDto(MrpResult result) {
        return new PriceCalculationDto(
            result.material().priceWithoutSurcharge().value(),
            result.netPrice().value()
        );
    }

    private StockCalculationDto toStockCalculationsDto(MrpResult result) {
        return new StockCalculationDto(
            result.daysProjectedStock(),
            BigDecimal.ZERO,
            result.riskLevel30Days().label()
        );
    }

    private ConsumptionCalculationDto toConsumptionCalculationsDto() {
        return new ConsumptionCalculationDto(BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
