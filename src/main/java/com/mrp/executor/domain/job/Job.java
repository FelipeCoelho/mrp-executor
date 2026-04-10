package com.mrp.executor.domain.job;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "jobs")
public class Job {

    @EmbeddedId
    private JobId id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private Integer priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime executedAt;

    private String result;

    protected Job() {
    }

    public Job(JobId id, String name, String type, Integer priority) {
        this.validateBusinessRules(name, type, priority);
        this.id = id;
        this.name = name;
        this.type = type;
        this.priority = priority;
        this.status = JobStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    private void validateBusinessRules(String name, String type, Integer priority) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nome do job é obrigatório");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Tipo do job é obrigatório");
        }
        if (priority == null || priority <= 0) {
            throw new IllegalArgumentException("Prioridade deve ser um número positivo");
        }
    }

    public void execute() {
        if (this.status == JobStatus.COMPLETED) {
            throw new IllegalStateException("Job já foi executado com sucesso");
        }
        if (this.status == JobStatus.RUNNING) {
            throw new IllegalStateException("Job já está em execução");
        }
        this.status = JobStatus.RUNNING;
        this.executedAt = LocalDateTime.now();
    }

    public void markAsCompleted(String result) {
        if (this.status != JobStatus.RUNNING) {
            throw new IllegalStateException("Apenas jobs em execução podem ser marcados como completos");
        }
        this.status = JobStatus.COMPLETED;
        this.result = result;
    }

    public void markAsFailed(String errorMessage) {
        this.status = JobStatus.FAILED;
        this.result = errorMessage;
    }

    public boolean canBeExecuted() {
        return this.status == JobStatus.PENDING;
    }

    // Getters
    public JobId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String type() {
        return type;
    }

    public Integer priority() {
        return priority;
    }

    public JobStatus status() {
        return status;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public LocalDateTime executedAt() {
        return executedAt;
    }

    public String result() {
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Job job = (Job) o;
        return Objects.equals(id, job.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
