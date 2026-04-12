package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.Stock;

import java.util.List;
import java.util.Optional;

public interface StockRepository {
    Optional<Stock> findByMaterialAndCenter(Material material, DistributionCenter center);
    List<Stock> findByMaterial(Material material);
    List<Stock> findByCenter(DistributionCenter center);
}
