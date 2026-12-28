package com.devconnect.service;

import com.devconnect.model.Project;
import com.devconnect.model.ProjectStatus;

import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<Project> getAllProjects();
    Optional<Project> getProjectById(Long id);

    /**
     * Creates a project owned by the developer in project.getOwnerId().
     * @throws RuntimeException if the title or ownerId is missing, or the owner doesn't exist
     */
    Project createProject(Project project);

    void deleteProject(Long id);

    /** Projects with the given status, e.g. ProjectStatus.OPEN. */
    List<Project> getProjectsByStatus(ProjectStatus status);

    /** Projects owned by the given developer ID. */
    List<Project> getProjectsByOwner(Long ownerId);
}
