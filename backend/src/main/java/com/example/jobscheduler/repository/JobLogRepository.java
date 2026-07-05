package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.Job;
import com.example.jobscheduler.domain.JobLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobLogRepository extends JpaRepository<JobLog, Long> {
    List<JobLog> findAllByJobOrderByCreatedAtAsc(Job job);
}
