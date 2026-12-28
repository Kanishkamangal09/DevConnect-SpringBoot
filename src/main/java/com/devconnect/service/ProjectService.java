package com.devconnect.service;

import com.devconnect.model.Project;
import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<Project> getAllProjects();
    Optional<Project> getProjectById(Long id);
    Project createProject(Project project);
    void deleteProject(Long id);

    /** Projects with the given status, e.g. "OPEN". */
    List<Project> getProjectsByStatus(String status);

    /** Projects owned by the given developer ID. */
    List<Project> getProjectsByOwner(Long ownerId);
}
