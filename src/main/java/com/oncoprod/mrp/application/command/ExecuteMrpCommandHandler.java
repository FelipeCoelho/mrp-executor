package com.oncoprod.mrp.application.command;

import com.oncoprod.mrp.domain.exception.InvalidParameterException;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.port.DistributionCenterRepository;
import com.oncoprod.mrp.domain.port.MaterialRepository;
import com.oncoprod.mrp.domain.port.MrpResultPersistence;
import com.oncoprod.mrp.domain.service.MrpCalculationService;
import com.oncoprod.mrp.domain.vo.CenterCode;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ExecuteMrpCommandHandler {
    private final MaterialRepository materialRepository;
    private final DistributionCenterRepository centerRepository;
    private final MrpCalculationService mrpService;
    private final MrpResultPersistence resultPersistence;

    public ExecuteMrpCommandHandler(
        MaterialRepository materialRepository,
        DistributionCenterRepository centerRepository,
        MrpCalculationService mrpService,
        MrpResultPersistence resultPersistence
    ) {
        this.materialRepository = materialRepository;
        this.centerRepository = centerRepository;
        this.mrpService = mrpService;
        this.resultPersistence = resultPersistence;
    }

    @Transactional
    public void handle(ExecuteMrpCommand command) {
        List<DistributionCenter> centers = command.distributionCenters()
            .stream()
            .map(CenterCode::of)
            .map(centerRepository::findByCode)
            .flatMap(java.util.Optional::stream)
            .collect(Collectors.toList());

        if (centers.isEmpty()) {
            throw new InvalidParameterException("No valid distribution centers found");
        }

        List<Material> materials = command.materialCategory()
            .map(materialRepository::findByCategory)
            .orElseGet(materialRepository::findActive);

        var results = materials.parallelStream()
            .flatMap(material -> centers.stream()
                .flatMap(center -> mrpService.executeMrpForMaterialCenter(
                    material,
                    center,
                    command.startExecutionDate()
                ).stream())
            )
            .collect(Collectors.toList());

        resultPersistence.saveAll(results);
    }
}
