package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.dto.JobDtos;
import com.example.jobscheduler.exception.ApiException;
import com.example.jobscheduler.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobService {
    private final JobRepository jobRepository;
    private final JobQueueRepository queueRepository;
    private final JobExecutionRepository executionRepository;
    private final JobLogRepository logRepository;
    private final DeadLetterEntryRepository deadLetterEntryRepository;
    private final RetryPolicyService retryPolicyService;
    private final WorkerRepository workerRepository;

    public JobService(JobRepository jobRepository, JobQueueRepository queueRepository,
            JobExecutionRepository executionRepository, JobLogRepository logRepository,
            DeadLetterEntryRepository deadLetterEntryRepository, RetryPolicyService retryPolicyService,
            WorkerRepository workerRepository, ProjectRepository projectRepository) {
        this.jobRepository = jobRepository;
        this.queueRepository = queueRepository;
        this.executionRepository = executionRepository;
        this.logRepository = logRepository;
        this.deadLetterEntryRepository = deadLetterEntryRepository;
        this.retryPolicyService = retryPolicyService;
        this.workerRepository = workerRepository;
    }

    public JobStatus resolveInitialStatus(Integer delaySeconds) {
        return delaySeconds != null && delaySeconds > 0 ? JobStatus.SCHEDULED : JobStatus.QUEUED;
    }

    @Transactional
    public Job createJob(JobQueue queue, String payload, Integer priority, Integer delaySeconds, Integer maxRetries) {
        Job job = new Job();
        job.setQueue(queue);
        job.setPayload(payload);
        job.setPriority(priority == null ? 0 : priority);
        job.setMaxRetries(maxRetries == null ? 3 : maxRetries);
        job.setJobType(delaySeconds != null && delaySeconds > 0 ? JobType.DELAYED : JobType.IMMEDIATE);
        job.setStatus(resolveInitialStatus(delaySeconds));
        if (job.getStatus() == JobStatus.SCHEDULED) {
            job.setScheduledAt(Instant.now().plus(delaySeconds, ChronoUnit.SECONDS));
        }
        job = jobRepository.save(job);
        log(job, "INFO", "Job created");
        return job;
    }

    public List<Job> listJobs(JobQueue queue, JobStatus status) {
        if (status == null) {
            return jobRepository.findAllByQueueOrderByCreatedAtDesc(queue);
        }
        return jobRepository.findAllByQueueAndStatusOrderByCreatedAtDesc(queue, status);
    }

    public Job getJob(Long jobId) {
        return jobRepository.findById(jobId).orElseThrow(() -> new ApiException("Job not found"));
    }

    public List<JobExecution> getExecutions(Job job) {
        return executionRepository.findAllByJobOrderByStartedAtAsc(job);
    }

    public List<JobLog> getLogs(Job job) {
        return logRepository.findAllByJobOrderByCreatedAtAsc(job);
    }

    @Transactional
    public Job retryJob(Long jobId) {
        Job job = getJob(jobId);
        if (job.getStatus() == JobStatus.DEAD_LETTER) {
            job.setStatus(JobStatus.QUEUED);
            job.setNextRetryAt(null);
            job.setRetryCount(0);
            job.setStartedAt(null);
            job.setCompletedAt(null);
            job.setClaimedAt(null);
            job.setLeaseExpiresAt(null);
            return jobRepository.save(job);
        }
        throw new ApiException("Only DLQ jobs can be retried");
    }

    @Transactional
    public void log(Job job, String level, String message) {
        JobLog jobLog = new JobLog();
        jobLog.setJob(job);
        jobLog.setLevel(level);
        jobLog.setMessage(message);
        logRepository.save(jobLog);
    }

    public Map<String, Long> statusDistribution() {
        return jobRepository.findAll().stream()
                .collect(Collectors.groupingBy(job -> job.getStatus().name(), Collectors.counting()));
    }

    public List<DeadLetterEntry> listDlq() {
        return deadLetterEntryRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Job retryDeadLetter(Long entryId) {
        DeadLetterEntry entry = deadLetterEntryRepository.findById(entryId)
                .orElseThrow(() -> new ApiException("DLQ entry not found"));
        Job job = entry.getJob();
        deadLetterEntryRepository.delete(entry);
        job.setStatus(JobStatus.QUEUED);
        job.setNextRetryAt(null);
        job.setRetryCount(0);
        job.setCompletedAt(null);
        job.setStartedAt(null);
        job.setClaimedAt(null);
        job.setLeaseExpiresAt(null);
        jobRepository.save(job);
        log(job, "INFO", "Recovered from DLQ");
        return job;
    }

    @Transactional
    public void processDueJobs() {
        Instant now = Instant.now();
        List<Job> scheduled = jobRepository.findAllByStatusAndScheduledAtLessThanEqual(JobStatus.SCHEDULED, now);
        for (Job job : scheduled) {
            job.setStatus(JobStatus.QUEUED);
            job.setScheduledAt(now);
            jobRepository.save(job);
            log(job, "INFO", "Scheduled job became queued");
        }
        List<Job> retryWait = jobRepository.findAllByStatusAndNextRetryAtLessThanEqual(JobStatus.RETRY_WAIT, now);
        for (Job job : retryWait) {
            job.setStatus(JobStatus.QUEUED);
            job.setNextRetryAt(null);
            jobRepository.save(job);
            log(job, "INFO", "Retry job re-queued");
        }
    }

    @Transactional
    public Optional<Job> claimNextJob(JobQueue queue) {
        Instant now = Instant.now();
        requeueDueJobs(now, queue);
        Optional<Job> maybeJob = jobRepository.findNextEligibleJob(queue.getId(), now);
        if (maybeJob.isEmpty()) {
            return Optional.empty();
        }
        Job job = maybeJob.get();
        if (queue.getPaused()) {
            return Optional.empty();
        }
        long activeCount = countActiveJobs(queue);
        if (activeCount >= queue.getConcurrencyLimit()) {
            return Optional.empty();
        }
        job.setStatus(JobStatus.CLAIMED);
        job.setClaimedAt(now);
        job.setLeaseExpiresAt(now.plus(60, ChronoUnit.SECONDS));
        jobRepository.save(job);
        return Optional.of(job);
    }

    public long countActiveJobs(JobQueue queue) {
        List<Job> active = jobRepository.findAllByQueueAndStatusInOrderByPriorityDescCreatedAtAsc(queue,
                List.of(JobStatus.CLAIMED, JobStatus.RUNNING));
        return active.size();
    }

    private void requeueDueJobs(Instant now, JobQueue queue) {
        List<Job> scheduled = jobRepository.findAllByStatusAndScheduledAtLessThanEqual(JobStatus.SCHEDULED, now);
        for (Job job : scheduled) {
            if (isSameQueue(job, queue)) {
                job.setStatus(JobStatus.QUEUED);
                job.setScheduledAt(now);
                jobRepository.save(job);
            }
        }

        List<Job> retryWait = jobRepository.findAllByStatusAndNextRetryAtLessThanEqual(JobStatus.RETRY_WAIT, now);
        for (Job job : retryWait) {
            if (isSameQueue(job, queue)) {
                job.setStatus(JobStatus.QUEUED);
                job.setNextRetryAt(null);
                jobRepository.save(job);
            }
        }
        jobRepository.flush();
    }

    private boolean isSameQueue(Job job, JobQueue queue) {
        return queue != null && queue.getId() != null
                && job.getQueue() != null && job.getQueue().getId() != null
                && queue.getId().equals(job.getQueue().getId());
    }

    @Transactional
    public JobExecution markStarted(Job job, Worker worker) {
        job.setStatus(JobStatus.RUNNING);
        job.setStartedAt(Instant.now());
        job.setClaimedAt(Instant.now());
        JobExecution execution = new JobExecution();
        execution.setJob(job);
        execution.setWorker(worker);
        execution.setAttemptNumber(job.getRetryCount() + 1);
        execution.setStatus(JobStatus.RUNNING);
        executionRepository.save(execution);
        log(job, "INFO", "Execution started");
        jobRepository.save(job);
        return execution;
    }

    @Transactional
    public Job completeJob(Job job, JobExecution execution, long durationMs) {
        job.setStatus(JobStatus.COMPLETED);
        job.setCompletedAt(Instant.now());
        job.setLeaseExpiresAt(null);
        execution.setStatus(JobStatus.COMPLETED);
        execution.setEndedAt(Instant.now());
        execution.setDurationMs(durationMs);
        executionRepository.save(execution);
        log(job, "INFO", "Execution completed");
        return jobRepository.save(job);
    }

    @Transactional
    public Job failJob(Job job, JobExecution execution, Exception exception) {
        Instant now = Instant.now();
        job.setStatus(JobStatus.RETRY_WAIT);
        job.setRetryCount(job.getRetryCount() + 1);
        job.setNextRetryAt(now.plusSeconds(calculateDelay(job, job.getRetryCount())));
        job.setLeaseExpiresAt(null);
        execution.setStatus(JobStatus.FAILED);
        execution.setEndedAt(now);
        execution.setErrorMessage(exception.getMessage());
        executionRepository.save(execution);
        executionRepository.flush();
        if (job.getRetryCount() > job.getMaxRetries()) {
            job.setStatus(JobStatus.DEAD_LETTER);
            job.setNextRetryAt(null);
            job.setCompletedAt(now);
            createDeadLetter(job, exception.getMessage());
            log(job, "ERROR", "Moved to DLQ: " + exception.getMessage());
        } else {
            log(job, "ERROR", "Job failed; scheduled retry " + job.getRetryCount());
        }
        jobRepository.flush();
        return jobRepository.save(job);
    }

    private int calculateDelay(Job job, int retryCount) {
        if (job.getQueue() == null || job.getQueue().getId() == null) {
            return 5;
        }
        JobQueue queue = queueRepository.findById(job.getQueue().getId()).orElse(null);
        RetryPolicy policy = queue != null ? queue.getRetryPolicy() : null;
        if (policy != null) {
            return retryPolicyService.calculateDelay(policy, retryCount);
        }
        return 5;
    }

    @Transactional
    public void createDeadLetter(Job job, String reason) {
        Job managedJob = jobRepository.findById(job.getId()).orElse(job);
        if (deadLetterEntryRepository.findByJob(managedJob).isEmpty()) {
            DeadLetterEntry entry = new DeadLetterEntry();
            entry.setJob(managedJob);
            entry.setReason(reason);
            deadLetterEntryRepository.save(entry);
        }
    }
}
