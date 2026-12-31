package com.devconnect.service;

import com.devconnect.dto.ProjectMemberResponse;
import com.devconnect.dto.project.CreateProjectRequest;
import com.devconnect.dto.project.ProjectApplicationRequest;
import com.devconnect.dto.project.ProjectResponse;
import com.devconnect.model.ProjectStatus;

import java.util.List;
import java.util.Optional;

/**
 * ProjectService defines the business operations for projects.
 * Inputs are request DTOs and outputs are ProjectResponse DTOs.
 */
public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    /** Returns Optional.empty() if not found (the controller turns that into 404). */
    Optional<ProjectResponse> getProjectById(Long id);

    /**
     * Creates a project owned by request.ownerDeveloperId.
     * The owner is added as an ACTIVE member with role OWNER.
     * @throws RuntimeException if the owner doesn't exist
     * @throws IllegalArgumentException if a required skill ID is not in the catalog
     */
    ProjectResponse createProject(CreateProjectRequest request);

    void deleteProject(Long id);

    /** Projects with the given status, e.g. ProjectStatus.OPEN. */
    List<ProjectResponse> getProjectsByStatus(ProjectStatus status);

    /** Projects owned by the given developer ID. */
    List<ProjectResponse> getProjectsByOwner(Long ownerId);

    /**
     * All members of a project (TICKET-016).
     * Returns Optional.empty() if the project does not exist.
     */
    Optional<List<ProjectMemberResponse>> getProjectMembers(Long projectId);

    /**
     * A developer applies to join a project (DC-63).
     * Stub for now — the business logic is added in a later lecture.
     * @throws UnsupportedOperationException always, until implemented
     */
    void applyToProject(Long projectId, ProjectApplicationRequest request);
}
