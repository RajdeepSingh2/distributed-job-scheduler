package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.JobQueue;
import com.example.jobscheduler.domain.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobQueueRepository extends JpaRepository<JobQueue, Long> {
    List<JobQueue> findAllByProjectOrderByCreatedAtDesc(Project project);
}
