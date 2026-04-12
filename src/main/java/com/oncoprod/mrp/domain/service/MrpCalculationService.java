package com.oncoprod.mrp.domain.service;

import com.oncoprod.mrp.domain.exception.InsufficientDataException;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.MrpResult;
import com.oncoprod.mrp.domain.port.ConsumptionRepository;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.port.MrpResultPersistence;
import com.oncoprod.mrp.domain.port.PremiseRepository;
import com.oncoprod.mrp.domain.port.StockRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@ApplicationScoped
public class MrpCalculationService {
    private final MaterialRepository materialRepository;
    private final StockRepository stockRepository;
    private final ConsumptionRepository consumptionRepository;
    private final PremiseRepository premiseRepository;
    private final MrpResultPersistence mrpResultPersistence;
    private final PriceCalculationService priceService;
    private final StockCalculationService stockService;
    private final ConsumptionCalculationService consumptionService;

    public MrpCalculationService(
        MaterialRepository materialRepository,
        StockRepository stockRepository,
        ConsumptionRepository consumptionRepository,
        PremiseRepository premiseRepository,
        MrpResultPersistence mrpResultPersistence,
        PriceCalculationService priceService,
        StockCalculationService stockService,
        ConsumptionCalculationService consumptionService
    ) {
        this.materialRepository = materialRepository;
        this.stockRepository = stockRepository;
        this.consumptionRepository = consumptionRepository;
        this.premiseRepository = premiseRepository;
        this.mrpResultPersistence = mrpResultPersistence;
        this.priceService = priceService;
        this.stockService = stockService;
        this.consumptionService = consumptionService;
    }

    public Optional<MrpResult> executeMrpForMaterialCenter(
        Material material,
        DistributionCenter center,
        LocalDate executionDate
    ) {
        var stock = stockRepository.findByMaterialAndCenter(material, center)
            .orElseThrow(() -> new InsufficientDataException(
                "Stock data not found for material: " + material.code()
            ));

        var consumption = consumptionRepository.findByMaterialAndCenter(material, center)
            .orElseThrow(() -> new InsufficientDataException(
                "Consumption data not found for material: " + material.code()
            ));

        var premise = premiseRepository.findHighestPrecedencePremise(material, center)
            .orElseThrow(() -> new InsufficientDataException(
                "Premise not found for material: " + material.code()
            ));

        var netPrice = priceService.calculateNetPrice(material, BigDecimal.ZERO, BigDecimal.ZERO);

        var monthlyForecast = consumption.monthlyDemand();
        var avgDailyConsumption = consumptionService.calculateAverageDailyConsumption(monthlyForecast);

        var daysProjectedStock = stockService.calculateDaysFreeStock(stock, avgDailyConsumption);

        var replenishmentQty = stockService.calculateReplenishmentQuantityWithoutConsignment(
            stock,
            monthlyForecast,
            premise
        );

        return Optional.of(MrpResult.builder()
            .material(material)
            .center(center)
            .stock(stock)
            .consumption(consumption)
            .executionDate(executionDate)
            .netPrice(netPrice)
            .proposedQuantity(replenishmentQty)
            .premiseApplied(premise)
            .daysProjectedStock(daysProjectedStock)
            .riskLevel30Days(stockService.calculateStockRisk30Days(daysProjectedStock))
            .riskLevel60Days(stockService.calculateStockRisk60Days(daysProjectedStock))
            .build());
    }
}
