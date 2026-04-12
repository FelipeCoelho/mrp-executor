package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.Consumption;
import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;

import java.util.List;
import java.util.Optional;

public interface ConsumptionRepository {
    Optional<Consumption> findByMaterialAndCenter(Material material, DistributionCenter center);
    List<Consumption> findByMaterial(Material material);
}
