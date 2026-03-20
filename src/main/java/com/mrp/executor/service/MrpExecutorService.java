package com.mrp.executor.service;

import com.mrp.executor.resource.MrpJob;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class MrpExecutorService {

    private static final Logger LOG = Logger.getLogger(MrpExecutorService.class);

    private final Map<String, MrpJob> jobStore = new ConcurrentHashMap<>();

    public List<MrpJob> listAll() {
        List<MrpJob> jobs = new ArrayList<>(jobStore.values());
        jobs.sort(Comparator.comparingInt(MrpJob::getPriority));
        return jobs;
    }

    public Optional<MrpJob> findById(String id) {
        return Optional.ofNullable(jobStore.get(id));
    }

    public MrpJob create(MrpJob job) {
        String id = UUID.randomUUID().toString();
        job.setId(id);
        job.setStatus("PENDING");
        job.setCreatedAt(LocalDateTime.now());
        jobStore.put(id, job);
        LOG.infof("Job created: %s [%s]", job.getName(), id);
        return job;
    }

    public Optional<MrpJob> execute(String id) {
        MrpJob job = jobStore.get(id);
        if (job == null) return Optional.empty();

        if ("COMPLETED".equals(job.getStatus()) || "RUNNING".equals(job.getStatus())) {
            LOG.warnf("Job %s is already in status: %s", id, job.getStatus());
            return Optional.of(job);
        }

        LOG.infof("Executing job: %s [%s]", job.getName(), id);
        job.setStatus("RUNNING");
        job.setExecutedAt(LocalDateTime.now());

        // Simulated execution logic
        try {
            Thread.sleep(100); // Simulate processing
            job.setStatus("COMPLETED");
            job.setResult("Executed successfully at " + LocalDateTime.now());
            LOG.infof("Job completed: %s", id);
        } catch (InterruptedException e) {
            job.setStatus("FAILED");
            job.setResult("Execution interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        return Optional.of(job);
    }

    public boolean delete(String id) {
        MrpJob removed = jobStore.remove(id);
        if (removed != null) {
            LOG.infof("Job deleted: %s", id);
            return true;
        }
        return false;
    }

    public Map<String, Long> getStats() {
        Map<String, Long> stats = new LinkedHashMap<>();
        stats.put("total", (long) jobStore.size());
        stats.put("pending", jobStore.values().stream().filter(j -> "PENDING".equals(j.getStatus())).count());
        stats.put("running", jobStore.values().stream().filter(j -> "RUNNING".equals(j.getStatus())).count());
        stats.put("completed", jobStore.values().stream().filter(j -> "COMPLETED".equals(j.getStatus())).count());
        stats.put("failed", jobStore.values().stream().filter(j -> "FAILED".equals(j.getStatus())).count());
        return stats;
    }
}
