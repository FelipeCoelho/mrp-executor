package com.mrp.executor.adapters.repository;

import com.mrp.executor.domain.job.Job;
import com.mrp.executor.domain.job.JobId;
import com.mrp.executor.domain.job.JobRepository;
import com.mrp.executor.domain.job.JobStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.*;

@ApplicationScoped
public class JobRepositoryPanache implements JobRepository {

    private final EntityManager entityManager;

    public JobRepositoryPanache(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void save(Job job) {
        if (entityManager.contains(job)) {
            entityManager.merge(job);
        } else {
            entityManager.persist(job);
        }
    }

    @Override
    public Optional<Job> findById(JobId id) {
        return Optional.ofNullable(entityManager.find(Job.class, id));
    }

    @Override
    public List<Job> findAll() {
        return entityManager.createQuery("SELECT j FROM Job j", Job.class)
            .getResultList();
    }

    @Override
    public boolean deleteById(JobId id) {
        Job job = entityManager.find(Job.class, id);
        if (job != null) {
            entityManager.remove(job);
            return true;
        }
        return false;
    }

    @Override
    public Map<String, Long> getStatsByStatus() {
        Map<String, Long> stats = new LinkedHashMap<>();
        
        for (JobStatus status : JobStatus.values()) {
            Long count = entityManager.createQuery(
                "SELECT COUNT(j) FROM Job j WHERE j.status = :status", Long.class)
                .setParameter("status", status)
                .getSingleResult();
            stats.put(status.name().toLowerCase(), count);
        }
        
        return stats;
    }
}
