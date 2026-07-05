package com.example.jobscheduler.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "job_logs")
@Getter
@Setter
public class JobLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(nullable = false)
    private String level = "INFO";

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
