package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.Job;
import com.example.jobscheduler.domain.JobExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {
    List<JobExecution> findAllByJobOrderByStartedAtAsc(Job job);
}
