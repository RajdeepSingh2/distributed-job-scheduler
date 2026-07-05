package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.task.scheduling.enabled=false")
@ActiveProfiles("test")
class SchedulerServiceFailureIntegrationTest {

    @Autowired
    private SchedulerService schedulerService;

    @Autowired
    private JobService jobService;

    @Autowired
    private WorkerService workerService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobExecutionRepository executionRepository;

    @Autowired
    private DeadLetterEntryRepository deadLetterEntryRepository;

    @Autowired
    private JobQueueRepository jobQueueRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void failJobShouldTransitionThroughRetryAndDlqWithoutStayingRunning() {
        User user = new User();
        user.setUsername("failure-user");
        user.setEmail("failure-user@example.com");
        user.setPasswordHash("hash");
        user = userRepository.save(user);

        Project project = new Project();
        project.setUser(user);
        project.setName("Failure Project");
        project = projectRepository.save(project);

        RetryPolicy retryPolicy = new RetryPolicy();
        retryPolicy.setStrategy(RetryStrategy.FIXED);
        retryPolicy.setBaseDelaySeconds(0);
        retryPolicy.setMaxDelaySeconds(0);
        retryPolicy.setMaxRetries(1);

        JobQueue queue = new JobQueue();
        queue.setProject(project);
        queue.setName("Failure Queue");
        queue.setRetryPolicy(retryPolicy);
        queue = jobQueueRepository.save(queue);

        Job job = jobService.createJob(queue, "{\"task\":\"FAIL\",\"message\":\"Intentional failure test\"}", 0, null,
                1);

        Worker worker = workerService.registerOrGetWorker();
        schedulerService.executeJob(job, worker);

        Job persistedJob = jobRepository.findById(job.getId()).orElseThrow();
        List<JobExecution> executions = executionRepository.findAllByJobOrderByStartedAtAsc(persistedJob);

        assertThat(persistedJob.getRetryCount()).isEqualTo(1);
        assertThat(persistedJob.getStatus()).isEqualTo(JobStatus.RETRY_WAIT);
        assertThat(persistedJob.getNextRetryAt()).isNotNull();
        assertThat(executions).isNotEmpty();
        assertThat(executions).anySatisfy(execution -> {
            assertThat(execution.getStatus()).isEqualTo(JobStatus.FAILED);
            assertThat(execution.getEndedAt()).isNotNull();
        });
        assertThat(executions).noneMatch(execution -> execution.getStatus() == JobStatus.RUNNING);

        jobService.processDueJobs();
        Job reclaimedJob = jobService.claimNextJob(queue).orElseThrow();
        schedulerService.executeJob(reclaimedJob, worker);

        Job finalJob = jobRepository.findById(job.getId()).orElseThrow();
        List<JobExecution> finalExecutions = executionRepository.findAllByJobOrderByStartedAtAsc(finalJob);

        assertThat(finalJob.getStatus()).isEqualTo(JobStatus.DEAD_LETTER);
        assertThat(finalJob.getRetryCount()).isEqualTo(2);
        assertThat(finalExecutions).hasSizeGreaterThanOrEqualTo(2);
        assertThat(finalExecutions).anySatisfy(execution -> {
            assertThat(execution.getStatus()).isEqualTo(JobStatus.FAILED);
            assertThat(execution.getEndedAt()).isNotNull();
        });
        assertThat(deadLetterEntryRepository.findByJob(finalJob)).isPresent();
    }
}
