package com.example.jobscheduler.controller;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.dto.JobDtos;
import com.example.jobscheduler.exception.ApiException;
import com.example.jobscheduler.repository.UserRepository;
import com.example.jobscheduler.service.JobService;
import com.example.jobscheduler.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class JobController {
    private final JobService jobService;
    private final QueueService queueService;
    private final UserRepository userRepository;

    public JobController(JobService jobService, QueueService queueService, UserRepository userRepository) {
        this.jobService = jobService;
        this.queueService = queueService;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/queues/{queueId}/jobs")
    public ResponseEntity<JobDtos.JobResponse> createJob(@PathVariable Long queueId,
            @Valid @RequestBody JobDtos.CreateJobRequest request) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        Job job = jobService.createJob(queue, request.payload(), request.priority(), request.delaySeconds(),
                request.maxRetries());
        return ResponseEntity.ok(toResponse(job));
    }

    @GetMapping("/api/queues/{queueId}/jobs")
    public List<JobDtos.JobResponse> listJobs(@PathVariable Long queueId,
            @RequestParam(required = false) String status) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        JobStatus jobStatus = status == null ? null : JobStatus.valueOf(status.toUpperCase());
        return jobService.listJobs(queue, jobStatus).stream().map(this::toResponse).toList();
    }

    @GetMapping("/api/jobs/{jobId}")
    public JobDtos.JobResponse getJob(@PathVariable Long jobId) {
        Job job = jobService.getJob(jobId);
        assertOwned(job.getQueue().getProject());
        return toResponse(job);
    }

    @GetMapping("/api/jobs/{jobId}/executions")
    public List<JobDtos.JobExecutionResponse> getExecutions(@PathVariable Long jobId) {
        Job job = jobService.getJob(jobId);
        assertOwned(job.getQueue().getProject());
        return jobService.getExecutions(job).stream().map(this::toExecutionResponse).toList();
    }

    @GetMapping("/api/jobs/{jobId}/logs")
    public List<JobDtos.JobLogResponse> getLogs(@PathVariable Long jobId) {
        Job job = jobService.getJob(jobId);
        assertOwned(job.getQueue().getProject());
        return jobService.getLogs(job).stream().map(this::toLogResponse).toList();
    }

    @PostMapping("/api/jobs/{jobId}/retry")
    public ResponseEntity<JobDtos.JobResponse> retryJob(@PathVariable Long jobId) {
        Job job = jobService.getJob(jobId);
        assertOwned(job.getQueue().getProject());
        return ResponseEntity.ok(toResponse(jobService.retryJob(jobId)));
    }

    @GetMapping("/api/queues/{queueId}/dlq")
    public List<JobDtos.DeadLetterEntryResponse> dlq(@PathVariable Long queueId) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        return jobService.listDlq().stream()
                .filter(entry -> entry.getJob().getQueue().getId().equals(queueId))
                .map(this::toDlqResponse)
                .toList();
    }

    @PostMapping("/api/dlq/{entryId}/retry")
    public JobDtos.JobResponse retryDlq(@PathVariable Long entryId) {
        Job job = jobService.retryDeadLetter(entryId);
        return toResponse(job);
    }

    private void assertOwned(Project project) {
        if (!project.getUser().getId().equals(currentUser().getId())) {
            throw new ApiException("Resource not accessible");
        }
    }

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow();
    }

    private JobDtos.JobResponse toResponse(Job job) {
        return new JobDtos.JobResponse(
                job.getId(),
                job.getQueue().getId(),
                job.getPayload(),
                job.getPriority(),
                job.getStatus().name(),
                job.getJobType().name(),
                job.getScheduledAt() == null ? null : job.getScheduledAt().toString(),
                job.getNextRetryAt() == null ? null : job.getNextRetryAt().toString(),
                job.getRetryCount(),
                job.getMaxRetries(),
                job.getClaimedAt() == null ? null : job.getClaimedAt().toString(),
                job.getLeaseExpiresAt() == null ? null : job.getLeaseExpiresAt().toString(),
                job.getCreatedAt().toString(),
                job.getStartedAt() == null ? null : job.getStartedAt().toString(),
                job.getCompletedAt() == null ? null : job.getCompletedAt().toString());
    }

    private JobDtos.JobExecutionResponse toExecutionResponse(JobExecution execution) {
        return new JobDtos.JobExecutionResponse(
                execution.getId(),
                execution.getJob().getId(),
                execution.getWorker() == null ? null : execution.getWorker().getId(),
                execution.getAttemptNumber(),
                execution.getStatus().name(),
                execution.getStartedAt().toString(),
                execution.getEndedAt() == null ? null : execution.getEndedAt().toString(),
                execution.getDurationMs(),
                execution.getErrorMessage());
    }

    private JobDtos.JobLogResponse toLogResponse(JobLog log) {
        return new JobDtos.JobLogResponse(log.getId(), log.getLevel(), log.getMessage(), log.getCreatedAt().toString());
    }

    private JobDtos.DeadLetterEntryResponse toDlqResponse(DeadLetterEntry entry) {
        return new JobDtos.DeadLetterEntryResponse(entry.getId(), entry.getJob().getId(), entry.getReason(),
                entry.getCreatedAt().toString());
    }
}
