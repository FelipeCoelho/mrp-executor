package com.oncoprod.mrp.application.dto;

public record DistributionCenterDto(
    String code,
    String description,
    String cnpj,
    boolean isPulmonaryCenter
) {}
