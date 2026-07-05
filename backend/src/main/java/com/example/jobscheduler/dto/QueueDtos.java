package com.example.jobscheduler.dto;

public class QueueDtos {
    public record CreateQueueRequest(String name, String description, Integer concurrencyLimit) {
    }

    public record QueueResponse(Long id, Long projectId, String name, String description, Integer concurrencyLimit,
            Boolean paused, String createdAt) {
    }

    public record QueueStatsResponse(Long queued, Long running, Long completed, Long deadLetter) {
    }
}
