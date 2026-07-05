package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.repository.JobRepository;
import com.example.jobscheduler.repository.JobQueueRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class SchedulerService {
    private final JobService jobService;
    private final QueueService queueService;
    private final WorkerService workerService;
    private final JobRepository jobRepository;
    private final JobQueueRepository queueRepository;
    private final ExecutorService executorService;
    private final TransactionTemplate transactionTemplate;

    public SchedulerService(JobService jobService, QueueService queueService, WorkerService workerService,
            JobRepository jobRepository, JobQueueRepository queueRepository,
            PlatformTransactionManager transactionManager,
            @Value("${app.executor.thread-pool-size}") int poolSize) {
        this.jobService = jobService;
        this.queueService = queueService;
        this.workerService = workerService;
        this.jobRepository = jobRepository;
        this.queueRepository = queueRepository;
        this.executorService = Executors.newFixedThreadPool(poolSize);
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Scheduled(fixedDelay = 5000)
    public void runSchedulerLoop() {
        jobService.processDueJobs();
        List<JobQueue> queues = queueRepository.findAll();
        for (JobQueue queue : queues) {
            if (queue.getPaused()) {
                continue;
            }
            while (true) {
                var claimed = jobService.claimNextJob(queue);
                if (claimed.isEmpty()) {
                    break;
                }
                Job job = claimed.get();
                Worker worker = workerService.registerOrGetWorker();
                workerService.heartbeat(worker, WorkerStatus.BUSY);
                executorService
                        .submit(() -> transactionTemplate.executeWithoutResult(status -> executeJob(job, worker)));
            }
        }
        workerService.registerOrGetWorker();
        workerService.heartbeat(workerService.registerOrGetWorker(), WorkerStatus.ONLINE);
    }

    @Transactional
    public void executeJob(Job job, Worker worker) {
        JobExecution execution = jobService.markStarted(job, worker);
        try {
            executePayload(job.getPayload());
            jobService.completeJob(job, execution, 1000L);
        } catch (Exception ex) {
            jobService.failJob(job, execution, ex);
        }
    }

    private void executePayload(String payload) throws InterruptedException {
        if (payload == null) {
            return;
        }
        if (payload.contains("SLEEP")) {
            int durationMs = extractInt(payload, "durationMs");
            Thread.sleep(Math.min(durationMs, 30000));
            return;
        }
        if (payload.contains("COMPUTE")) {
            int iterations = extractInt(payload, "iterations");
            for (int i = 0; i < iterations; i++) {
                Math.sqrt(i);
            }
            return;
        }
        if (payload.contains("FAIL")) {
            throw new IllegalStateException("Demo failure");
        }
    }

    private int extractInt(String payload, String key) {
        String marker = key + "";
        if (!payload.contains(key)) {
            return 0;
        }
        int start = payload.indexOf(key);
        int colon = payload.indexOf(':', start);
        int end = payload.indexOf('}', colon);
        if (end < 0) {
            end = payload.length();
        }
        if (colon >= 0) {
            return Integer.parseInt(payload.substring(colon + 1, end).replaceAll("[^0-9-]", ""));
        }
        return 0;
    }
}
