package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.MrpResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MrpResultPersistence {
    void save(MrpResult result);
    void saveAll(List<MrpResult> results);
    void deleteByExecutionDateBefore(LocalDate date);
    Optional<MrpResult> findByMaterialCenterAndDate(
        Material material,
        DistributionCenter center,
        LocalDate date
    );
    List<MrpResult> findPaginated(
        Optional<LocalDate> executionDate,
        Optional<String> materialCode,
        int page,
        int pageSize
    );
    long count(Optional<LocalDate> executionDate, Optional<String> materialCode);
}
