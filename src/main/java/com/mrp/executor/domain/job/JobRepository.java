package com.mrp.executor.domain.job;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface JobRepository {
    
    void save(Job job);
    
    Optional<Job> findById(JobId id);
    
    List<Job> findAll();
    
    boolean deleteById(JobId id);
    
    Map<String, Long> getStatsByStatus();
}
