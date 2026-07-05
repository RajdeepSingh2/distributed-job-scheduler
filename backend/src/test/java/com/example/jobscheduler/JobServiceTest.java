package com.example.jobscheduler;

import com.example.jobscheduler.domain.Job;
import com.example.jobscheduler.domain.JobQueue;
import com.example.jobscheduler.domain.JobStatus;
import com.example.jobscheduler.domain.JobType;
import com.example.jobscheduler.service.JobService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JobServiceTest {

    private final JobService jobService = new JobService(null, null, null, null, null, null, null, null);

    @Test
    void immediateJobStartsQueued() {
        Job job = new Job();
        job.setJobType(JobType.IMMEDIATE);
        job.setStatus(JobStatus.QUEUED);
        assertEquals(JobStatus.QUEUED, jobService.resolveInitialStatus(0));
    }

    @Test
    void delayedJobStartsScheduled() {
        Job job = new Job();
        job.setJobType(JobType.IMMEDIATE);
        job.setStatus(JobStatus.QUEUED);
        assertEquals(JobStatus.SCHEDULED, jobService.resolveInitialStatus(15));
    }
}
