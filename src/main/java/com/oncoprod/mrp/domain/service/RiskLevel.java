package com.oncoprod.mrp.domain.service;

public enum RiskLevel {
    LOW("Baixo"),
    HIGH("Alto");

    private final String label;

    RiskLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
