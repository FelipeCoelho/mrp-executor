package com.oncoprod.mrp.domain.port;

import com.oncoprod.mrp.domain.model.DistributionCenter;
import com.oncoprod.mrp.domain.vo.CenterCode;

import java.util.List;
import java.util.Optional;

public interface DistributionCenterRepository {
    Optional<DistributionCenter> findByCode(CenterCode code);
    Optional<DistributionCenter> findDomainById(Long id);
    List<DistributionCenter> findAllCenters();
    void save(DistributionCenter center);
}
