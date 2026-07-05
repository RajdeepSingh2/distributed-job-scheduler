package com.example.jobscheduler.domain;

public enum JobStatus {
    QUEUED,
    SCHEDULED,
    CLAIMED,
    RUNNING,
    COMPLETED,
    FAILED,
    RETRY_WAIT,
    DEAD_LETTER
}
