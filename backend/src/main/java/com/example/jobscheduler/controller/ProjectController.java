package com.example.jobscheduler.controller;

import com.example.jobscheduler.domain.Project;
import com.example.jobscheduler.domain.User;
import com.example.jobscheduler.dto.ProjectDtos;
import com.example.jobscheduler.repository.UserRepository;
import com.example.jobscheduler.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final UserRepository userRepository;

    public ProjectController(ProjectService projectService, UserRepository userRepository) {
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<ProjectDtos.ProjectResponse> createProject(
            @Valid @RequestBody ProjectDtos.CreateProjectRequest request) {
        User user = currentUser();
        Project project = projectService.createProject(user, request.name(), request.description());
        return ResponseEntity.ok(toResponse(project));
    }

    @GetMapping
    public List<ProjectDtos.ProjectResponse> listProjects() {
        return projectService.listProjects(currentUser()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ProjectDtos.ProjectResponse getProject(@PathVariable Long id) {
        return toResponse(projectService.getProject(currentUser(), id));
    }

    private User currentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElseThrow();
    }

    private ProjectDtos.ProjectResponse toResponse(Project project) {
        return new ProjectDtos.ProjectResponse(project.getId(), project.getName(), project.getDescription(),
                project.getCreatedAt().toString());
    }
}
