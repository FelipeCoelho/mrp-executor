package com.oncoprod.mrp.domain.model;

import com.oncoprod.mrp.domain.vo.CenterCode;

public class DistributionCenter {
    private final Long id;
    private final CenterCode code;
    private final String description;
    private final String cnpj;
    private final boolean isPulmonaryCenter;

    private DistributionCenter(
        Long id,
        CenterCode code,
        String description,
        String cnpj,
        boolean isPulmonaryCenter
    ) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.cnpj = cnpj;
        this.isPulmonaryCenter = isPulmonaryCenter;
    }

    public static DistributionCenter create(
        CenterCode code,
        String description,
        String cnpj
    ) {
        return new DistributionCenter(null, code, description, cnpj, false);
    }

    public static DistributionCenter restore(
        Long id,
        CenterCode code,
        String description,
        String cnpj,
        boolean isPulmonaryCenter
    ) {
        return new DistributionCenter(id, code, description, cnpj, isPulmonaryCenter);
    }

    public Long id() { return id; }
    public CenterCode code() { return code; }
    public String description() { return description; }
    public String cnpj() { return cnpj; }
    public boolean isPulmonaryCenter() { return isPulmonaryCenter; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DistributionCenter center)) return false;
        return code.equals(center.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }
}
