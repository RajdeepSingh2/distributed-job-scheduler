package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.exception.ApiException;
import com.example.jobscheduler.repository.JobRepository;
import com.example.jobscheduler.repository.JobQueueRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QueueService {
    private final JobQueueRepository jobQueueRepository;
    private final JobRepository jobRepository;

    public QueueService(JobQueueRepository jobQueueRepository, JobRepository jobRepository) {
        this.jobQueueRepository = jobQueueRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public JobQueue createQueue(Project project, String name, String description, Integer concurrencyLimit) {
        JobQueue queue = new JobQueue();
        queue.setProject(project);
        queue.setName(name);
        queue.setDescription(description);
        queue.setConcurrencyLimit(concurrencyLimit == null ? 1 : concurrencyLimit);
        RetryPolicy policy = new RetryPolicy();
        queue.setRetryPolicy(policy);
        return jobQueueRepository.save(queue);
    }

    public List<JobQueue> listQueues(Project project) {
        return jobQueueRepository.findAllByProjectOrderByCreatedAtDesc(project);
    }

    public JobQueue getQueue(Long queueId) {
        return jobQueueRepository.findById(queueId).orElseThrow(() -> new ApiException("Queue not found"));
    }

    @Transactional
    public JobQueue pauseQueue(Long queueId) {
        JobQueue queue = getQueue(queueId);
        queue.setPaused(true);
        return jobQueueRepository.save(queue);
    }

    @Transactional
    public JobQueue resumeQueue(Long queueId) {
        JobQueue queue = getQueue(queueId);
        queue.setPaused(false);
        return jobQueueRepository.save(queue);
    }

    public JobQueueStats stats(JobQueue queue) {
        return new JobQueueStats(
                jobRepository.findAllByQueueAndStatus(queue, JobStatus.QUEUED).size(),
                jobRepository.findAllByQueueAndStatus(queue, JobStatus.RUNNING).size(),
                jobRepository.findAllByQueueAndStatus(queue, JobStatus.COMPLETED).size(),
                jobRepository.findAllByQueueAndStatus(queue, JobStatus.DEAD_LETTER).size());
    }

    public record JobQueueStats(long queued, long running, long completed, long deadLetter) {
    }
}
