package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectUpdateRequest;

import java.util.List;

/**
 * Project use cases. Mirrors {@link DeveloperService} in shape, with the extra lookup of projects
 * by owning developer.
 */
public interface ProjectService {

    /**
     * Creates a project for an existing developer.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException  if the developer id
     *                                                                       does not exist
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if that developer
     *                                                                       already has a project with the same title
     */
    ProjectResponse createProject(ProjectCreateRequest request);

    /** All projects, as compact summaries. Empty list when there are none. */
    List<ProjectSummaryResponse> getAllProjects();

    /**
     * One project, with its owning developer as a summary.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no such project
     */
    ProjectResponse getProjectById(Long id);

    /**
     * Replaces every client-settable field (PUT), including the owning developer. The id and
     * createdAt are preserved.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException  if the project or the
     *                                                                       target developer does not exist
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException on a title clash
     *                                                                       within the owning developer
     */
    ProjectResponse replaceProject(Long id, ProjectUpdateRequest request);

    /**
     * Applies only the fields present in the request (PATCH); omitted fields stay unchanged.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException  if the project or the
     *                                                                       target developer does not exist
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException on a title clash
     *                                                                       within the owning developer
     */
    ProjectResponse patchProject(Long id, ProjectPatchRequest request);

    /** Projects using the given technology, matched without regard to case. */
    List<ProjectSummaryResponse> getProjectsByTechSkill(String skill);

    /**
     * Projects belonging to one developer, over the entity relationship.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no such developer,
     *                                                                       which distinguishes an unknown developer from one with no projects
     */
    List<ProjectSummaryResponse> getProjectsByDeveloperId(Long developerId);
}
