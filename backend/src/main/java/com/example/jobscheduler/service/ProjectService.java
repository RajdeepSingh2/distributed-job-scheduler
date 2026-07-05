package com.example.jobscheduler.service;

import com.example.jobscheduler.domain.Project;
import com.example.jobscheduler.domain.User;
import com.example.jobscheduler.exception.ApiException;
import com.example.jobscheduler.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional
    public Project createProject(User user, String name, String description) {
        Project project = new Project();
        project.setUser(user);
        project.setName(name);
        project.setDescription(description);
        return projectRepository.save(project);
    }

    public List<Project> listProjects(User user) {
        return projectRepository.findAllByUserOrderByCreatedAtDesc(user);
    }

    public Project getProject(User user, Long id) {
        Project project = projectRepository.findById(id).orElseThrow(() -> new ApiException("Project not found"));
        if (!project.getUser().getId().equals(user.getId())) {
            throw new ApiException("Project not accessible");
        }
        return project;
    }
}
