package com.example.jobscheduler.repository;

import com.example.jobscheduler.domain.Job;
import com.example.jobscheduler.domain.JobQueue;
import com.example.jobscheduler.domain.JobStatus;
import com.example.jobscheduler.domain.Project;
import com.example.jobscheduler.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class JobRepositoryTest {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobQueueRepository jobQueueRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindNextEligibleJobWithSnakeCaseColumns() {
        User user = new User();
        user.setUsername("tester");
        user.setEmail("tester@example.com");
        user.setPasswordHash("hash");
        user = userRepository.save(user);

        Project project = new Project();
        project.setUser(user);
        project.setName("Test Project");
        project = projectRepository.save(project);

        JobQueue queue = new JobQueue();
        queue.setProject(project);
        queue.setName("Test Queue");
        queue = jobQueueRepository.save(queue);

        Job job = new Job();
        job.setQueue(queue);
        job.setPayload("payload");
        job.setPriority(5);
        job.setStatus(JobStatus.QUEUED);
        job.setScheduledAt(Instant.now().minusSeconds(60));
        job.setCreatedAt(Instant.now().minusSeconds(120));
        job = jobRepository.save(job);

        Optional<Job> nextEligibleJob = jobRepository.findNextEligibleJob(queue.getId(), Instant.now());

        assertThat(nextEligibleJob).isPresent();
        assertThat(nextEligibleJob.get().getId()).isEqualTo(job.getId());
    }
}
