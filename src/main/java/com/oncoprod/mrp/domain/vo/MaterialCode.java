package com.oncoprod.mrp.domain.vo;

import java.util.Objects;

public record MaterialCode(String value) {
    public MaterialCode {
        Objects.requireNonNull(value, "Material code cannot be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("Material code cannot be empty");
        }
    }

    public static MaterialCode of(String code) {
        return new MaterialCode(code.toUpperCase().trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
