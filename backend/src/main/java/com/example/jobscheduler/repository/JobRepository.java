package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.Job;
import com.example.jobscheduler.domain.JobQueue;
import com.example.jobscheduler.domain.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findAllByQueueOrderByCreatedAtDesc(JobQueue queue);

    List<Job> findAllByQueueAndStatus(JobQueue queue, JobStatus status);

    List<Job> findAllByQueueAndStatusOrderByCreatedAtDesc(JobQueue queue, JobStatus status);

    List<Job> findAllByQueueAndStatusInOrderByPriorityDescCreatedAtAsc(JobQueue queue, List<JobStatus> statuses);

    @Query(value = "SELECT * FROM jobs j WHERE j.queue_id = :queueId AND j.status IN ('QUEUED','SCHEDULED','RETRY_WAIT') AND (j.scheduled_at <= :now OR j.status != 'SCHEDULED') AND (j.next_retry_at IS NULL OR j.next_retry_at <= :now) ORDER BY j.priority DESC, j.created_at ASC LIMIT 1 FOR UPDATE SKIP LOCKED", nativeQuery = true)
    Optional<Job> findNextEligibleJob(@Param("queueId") Long queueId, @Param("now") Instant now);

    List<Job> findAllByStatus(JobStatus status);

    List<Job> findAllByStatusAndScheduledAtLessThanEqual(JobStatus status, Instant scheduledAt);

    List<Job> findAllByStatusAndNextRetryAtLessThanEqual(JobStatus status, Instant nextRetryAt);
}
