package com.mrp.executor.application.job;

import com.mrp.executor.domain.job.Job;
import com.mrp.executor.domain.job.JobId;
import com.mrp.executor.domain.job.JobRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class JobApplicationService {

    private static final Logger LOG = Logger.getLogger(JobApplicationService.class);

    private final JobRepository repository;

    public JobApplicationService(JobRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public JobResponse create(CreateJobCommand command) {
        JobId id = JobId.generate();
        Job job = new Job(id, command.name(), command.type(), command.priority());
        repository.save(job);
        LOG.infof("Job criado: %s [%s]", job.name(), id.value());
        return JobResponse.from(job);
    }

    public List<JobResponse> listAll() {
        return repository.findAll().stream()
            .sorted(Comparator.comparingInt(Job::priority))
            .map(JobResponse::from)
            .toList();
    }

    public Optional<JobResponse> findById(String id) {
        return repository.findById(new JobId(id))
            .map(JobResponse::from);
    }

    @Transactional
    public Optional<JobResponse> execute(String id) {
        Optional<Job> jobOpt = repository.findById(new JobId(id));
        
        if (jobOpt.isEmpty()) {
            return Optional.empty();
        }

        Job job = jobOpt.get();

        if (!job.canBeExecuted()) {
            LOG.warnf("Job %s não pode ser executado. Status atual: %s", id, job.status());
            return Optional.of(JobResponse.from(job));
        }

        LOG.infof("Executando job: %s [%s]", job.name(), id);
        job.execute();
        repository.save(job);

        // Simulação de execução
        try {
            Thread.sleep(100);
            job.markAsCompleted("Executado com sucesso em " + LocalDateTime.now());
            LOG.infof("Job completado: %s", id);
        } catch (InterruptedException e) {
            job.markAsFailed("Execução interrompida: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        repository.save(job);
        return Optional.of(JobResponse.from(job));
    }

    @Transactional
    public boolean delete(String id) {
        boolean deleted = repository.deleteById(new JobId(id));
        if (deleted) {
            LOG.infof("Job deletado: %s", id);
        }
        return deleted;
    }

    public Map<String, Long> getStats() {
        Map<String, Long> stats = repository.getStatsByStatus();
        stats.put("total", (long) repository.findAll().size());
        return stats;
    }
}
