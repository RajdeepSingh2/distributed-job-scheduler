package com.example.jobscheduler.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workers")
@Getter
@Setter
public class Worker {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String workerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkerStatus status = WorkerStatus.ONLINE;

    @Column
    private Instant lastHeartbeatAt = Instant.now();

    @Column(nullable = false)
    private Instant startedAt = Instant.now();

    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL)
    private List<JobExecution> executions = new ArrayList<>();
}
