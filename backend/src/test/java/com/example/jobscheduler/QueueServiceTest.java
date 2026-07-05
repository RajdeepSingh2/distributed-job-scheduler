package com.example.jobscheduler;

import com.example.jobscheduler.domain.JobQueue;
import com.example.jobscheduler.repository.JobRepository;
import com.example.jobscheduler.repository.JobQueueRepository;
import com.example.jobscheduler.service.QueueService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueueServiceTest {

    private final JobQueueRepository queueRepository = Mockito.mock(JobQueueRepository.class);
    private final JobRepository jobRepository = Mockito.mock(JobRepository.class);
    private final QueueService queueService = new QueueService(queueRepository, jobRepository);

    @Test
    void pauseAndResumeToggleQueueState() {
        JobQueue queue = new JobQueue();
        queue.setPaused(false);
        Mockito.when(queueRepository.findById(1L)).thenReturn(java.util.Optional.of(queue));
        Mockito.when(queueRepository.save(queue)).thenAnswer(invocation -> invocation.getArgument(0));

        queueService.pauseQueue(1L);
        assertTrue(queue.getPaused());

        queueService.resumeQueue(1L);
        assertFalse(queue.getPaused());
    }
}
