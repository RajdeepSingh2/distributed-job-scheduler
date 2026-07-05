package com.example.jobscheduler.controller;

import com.example.jobscheduler.dto.JobDtos;
import com.example.jobscheduler.service.JobService;
import com.example.jobscheduler.service.WorkerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final JobService jobService;
    private final WorkerService workerService;

    public DashboardController(JobService jobService, WorkerService workerService) {
        this.jobService = jobService;
        this.workerService = workerService;
    }

    @GetMapping("/summary")
    public JobDtos.DashboardSummaryResponse summary() {
        Map<String, Long> counts = jobService.statusDistribution();
        return new JobDtos.DashboardSummaryResponse(
                counts.getOrDefault("QUEUED", 0L),
                counts.getOrDefault("RUNNING", 0L),
                counts.getOrDefault("COMPLETED", 0L),
                counts.getOrDefault("DEAD_LETTER", 0L),
                (long) workerService.listWorkers().size());
    }

    @GetMapping("/status-distribution")
    public List<JobDtos.StatusDistributionResponse> statusDistribution() {
        return jobService.statusDistribution().entrySet().stream()
                .map(entry -> new JobDtos.StatusDistributionResponse(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}
