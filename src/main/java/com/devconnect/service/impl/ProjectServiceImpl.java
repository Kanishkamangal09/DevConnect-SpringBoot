package com.devconnect.service.impl;

import com.devconnect.model.Project;
import com.devconnect.repository.ProjectRepository;
import com.devconnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ProjectServiceImpl stores projects in PostgreSQL via ProjectRepository (TICKET-012).
 * No more in-memory HashMap — projects survive restarts.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    // Constructor injection — Spring provides the ProjectRepository bean
    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
        // Hibernate generates: SELECT * FROM projects
    }

    @Override
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
        // Hibernate generates: SELECT * FROM projects WHERE id = ?
    }

    @Override
    @Transactional
    public Project createProject(Project project) {
        if (project.getTitle() == null || project.getTitle().isBlank()) {
            throw new RuntimeException("Project title is required");
        }

        if (project.getTechStack() == null) {
            project.setTechStack(new ArrayList<>());
        }

        // Ignore any "id" sent in the request — the database assigns it
        project.setId(null);

        // save() generates: INSERT INTO projects (...) VALUES (...)
        // @PrePersist sets createdAt/updatedAt and defaults status to "OPEN"
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new RuntimeException("Project not found: " + id);
        }
        projectRepository.deleteById(id);
        // Hibernate generates: DELETE FROM project_tech_stack ... then DELETE FROM projects WHERE id = ?
    }

    @Override
    public List<Project> getProjectsByStatus(String status) {
        return projectRepository.findByStatus(status);
    }

    @Override
    public List<Project> getProjectsByOwner(Long ownerId) {
        return projectRepository.findByOwnerId(ownerId);
    }
}
