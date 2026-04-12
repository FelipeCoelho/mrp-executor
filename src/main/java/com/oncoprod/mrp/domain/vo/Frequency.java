package com.oncoprod.mrp.domain.vo;

public enum Frequency {
    ONCE("Único"),
    DAILY("Diário"),
    WEEKLY("Semanal"),
    BIWEEKLY("Quinzenal"),
    MONTHLY("Mensal");

    private final String label;

    Frequency(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
