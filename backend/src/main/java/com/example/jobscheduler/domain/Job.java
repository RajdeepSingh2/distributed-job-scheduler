package com.example.jobscheduler.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs", indexes = {
        @Index(name = "idx_job_status", columnList = "status"),
        @Index(name = "idx_job_queue_status", columnList = "queue_id, status"),
        @Index(name = "idx_job_scheduled_at", columnList = "scheduledAt"),
        @Index(name = "idx_job_next_retry_at", columnList = "nextRetryAt")
})
@Getter
@Setter
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_id", nullable = false)
    private JobQueue queue;

    @Column(length = 4000)
    private String payload;

    @Column(nullable = false)
    private Integer priority = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status = JobStatus.QUEUED;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobType jobType = JobType.IMMEDIATE;

    @Column(nullable = false)
    private Instant scheduledAt = Instant.now();

    @Column
    private Instant nextRetryAt;

    @Column(nullable = false)
    private Integer retryCount = 0;

    @Column(nullable = false)
    private Integer maxRetries = 3;

    @Column
    private Instant claimedAt;

    @Column
    private Instant leaseExpiresAt;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    @Column
    private Instant startedAt;

    @Column
    private Instant completedAt;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobExecution> executions = new ArrayList<>();

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JobLog> logs = new ArrayList<>();
}
