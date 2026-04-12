package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.model.Premise;

import java.util.List;
import java.util.Optional;

public interface PremiseRepository {
    Optional<Premise> findHighestPrecedencePremise(Material material, DistributionCenter center);
    List<Premise> findByCategory(String category);
}
