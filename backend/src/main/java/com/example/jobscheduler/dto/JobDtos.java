package com.example.jobscheduler.dto;

public class JobDtos {
    public record CreateJobRequest(String payload, Integer priority, Integer delaySeconds, Integer maxRetries) {
    }

    public record JobResponse(Long id, Long queueId, String payload, Integer priority, String status, String jobType,
            String scheduledAt, String nextRetryAt, Integer retryCount, Integer maxRetries, String claimedAt,
            String leaseExpiresAt, String createdAt, String startedAt, String completedAt) {
    }

    public record JobExecutionResponse(Long id, Long jobId, Long workerId, Integer attemptNumber, String status,
            String startedAt, String endedAt, Long durationMs, String errorMessage) {
    }

    public record JobLogResponse(Long id, String level, String message, String createdAt) {
    }

    public record DeadLetterEntryResponse(Long id, Long jobId, String reason, String createdAt) {
    }

    public record DashboardSummaryResponse(Long queued, Long running, Long completed, Long deadLetter,
            Long onlineWorkers) {
    }

    public record StatusDistributionResponse(String status, Long count) {
    }
}
