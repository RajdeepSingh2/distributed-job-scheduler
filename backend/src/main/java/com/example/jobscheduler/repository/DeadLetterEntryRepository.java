package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.DeadLetterEntry;
import com.example.jobscheduler.domain.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeadLetterEntryRepository extends JpaRepository<DeadLetterEntry, Long> {
    Optional<DeadLetterEntry> findByJob(Job job);

    List<DeadLetterEntry> findAllByOrderByCreatedAtDesc();
}
