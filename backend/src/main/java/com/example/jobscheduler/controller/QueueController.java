package com.example.jobscheduler.controller;

import com.example.jobscheduler.domain.*;
import com.example.jobscheduler.dto.QueueDtos;
import com.example.jobscheduler.repository.ProjectRepository;
import com.example.jobscheduler.repository.UserRepository;
import com.example.jobscheduler.service.JobService;
import com.example.jobscheduler.service.ProjectService;
import com.example.jobscheduler.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
public class QueueController {
    private final ProjectService projectService;
    private final QueueService queueService;
    private final JobService jobService;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public QueueController(ProjectService projectService, QueueService queueService, JobService jobService,
            ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectService = projectService;
        this.queueService = queueService;
        this.jobService = jobService;
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/api/projects/{projectId}/queues")
    public ResponseEntity<QueueDtos.QueueResponse> createQueue(@PathVariable Long projectId,
            @Valid @RequestBody QueueDtos.CreateQueueRequest request) {
        Project project = projectService.getProject(currentUser(), projectId);
        JobQueue queue = queueService.createQueue(project, request.name(), request.description(),
                request.concurrencyLimit());
        return ResponseEntity.ok(toResponse(queue));
    }

    @GetMapping("/api/projects/{projectId}/queues")
    public List<QueueDtos.QueueResponse> listQueues(@PathVariable Long projectId) {
        Project project = projectService.getProject(currentUser(), projectId);
        return queueService.listQueues(project).stream().map(this::toResponse).toList();
    }

    @GetMapping("/api/queues/{queueId}")
    public QueueDtos.QueueResponse getQueue(@PathVariable Long queueId) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        return toResponse(queue);
    }

    @PostMapping("/api/queues/{queueId}/pause")
    public QueueDtos.QueueResponse pauseQueue(@PathVariable Long queueId) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        return toResponse(queueService.pauseQueue(queueId));
    }

    @PostMapping("/api/queues/{queueId}/resume")
    public QueueDtos.QueueResponse resumeQueue(@PathVariable Long queueId) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        return toResponse(queueService.resumeQueue(queueId));
    }

    @GetMapping("/api/queues/{queueId}/stats")
    public QueueDtos.QueueStatsResponse stats(@PathVariable Long queueId) {
        JobQueue queue = queueService.getQueue(queueId);
        assertOwned(queue.getProject());
        QueueService.JobQueueStats stats = queueService.stats(queue);
        return new QueueDtos.QueueStatsResponse(stats.queued(), stats.running(), stats.completed(), stats.deadLetter());
    }

    private void assertOwned(Project project) {
        if (!project.getUser().getId().equals(currentUser().getId())) {
            throw new RuntimeException("Queue not accessible");
        }
    }

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow();
    }

    private QueueDtos.QueueResponse toResponse(JobQueue queue) {
        return new QueueDtos.QueueResponse(queue.getId(), queue.getProject().getId(), queue.getName(),
                queue.getDescription(), queue.getConcurrencyLimit(), queue.getPaused(),
                queue.getCreatedAt().toString());
    }
}
