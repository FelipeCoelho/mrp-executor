package com.oncoprod.mrp.domain.vo;

import java.util.Objects;

public record CenterCode(String value) {
    public CenterCode {
        Objects.requireNonNull(value, "Center code cannot be null");
        if (!value.matches("^[A-Z]{2}\\d{2}$")) {
            throw new IllegalArgumentException(
                "Center code must follow pattern: XXYY (e.g., DF22)"
            );
        }
    }

    public static CenterCode of(String code) {
        return new CenterCode(code.toUpperCase().trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
