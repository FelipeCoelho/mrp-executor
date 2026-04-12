package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.Material;
import com.oncoprod.mrp.domain.vo.MaterialCode;

import java.util.List;
import java.util.Optional;

public interface MaterialRepository {
    Optional<Material> findByCode(MaterialCode code);
    Optional<Material> findDomainById(Long id);
    List<Material> findByCategory(String category);
    List<Material> findActive();
    void save(Material material);
}
