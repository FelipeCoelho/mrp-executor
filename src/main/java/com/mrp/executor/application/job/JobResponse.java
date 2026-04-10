package com.mrp.executor.application.job;

import com.mrp.executor.domain.job.Job;

import java.time.LocalDateTime;

public record JobResponse(
    String id,
    String name,
    String type,
    Integer priority,
    String status,
    LocalDateTime createdAt,
    LocalDateTime executedAt,
    String result
) {
    public static JobResponse from(Job job) {
        return new JobResponse(
            job.id().value(),
            job.name(),
            job.type(),
            job.priority(),
            job.status().name(),
            job.createdAt(),
            job.executedAt(),
            job.result()
        );
    }
}
