package com.example.jobscheduler.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "retry_policies")
@Getter
@Setter
public class RetryPolicy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RetryStrategy strategy = RetryStrategy.FIXED;

    @Column(nullable = false)
    private Integer baseDelaySeconds = 10;

    @Column(nullable = false)
    private Integer maxDelaySeconds = 60;

    @Column(nullable = false)
    private Integer maxRetries = 3;
}
