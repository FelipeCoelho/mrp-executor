package com.mrp.executor.domain.job;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class JobId implements Serializable {

    private String value;

    protected JobId() {
    }

    public JobId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("JobId não pode ser nulo ou vazio");
        }
        this.value = value;
    }

    public static JobId generate() {
        return new JobId(UUID.randomUUID().toString());
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        JobId jobId = (JobId) o;
        return Objects.equals(value, jobId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
