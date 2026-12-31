package com.devconnect.controller;

import com.devconnect.dto.ProjectMemberResponse;
import com.devconnect.dto.project.CreateProjectRequest;
import com.devconnect.dto.project.ProjectApplicationRequest;
import com.devconnect.dto.project.ProjectResponse;
import com.devconnect.model.ProjectStatus;
import com.devconnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for Project resources in DevConnect.
 *
 * Thin by design: HTTP concerns only (parsing, validation trigger, status codes).
 * All business logic lives in {@link ProjectService}.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * POST /api/v1/projects
     *
     * @Valid runs CreateProjectRequest's Bean Validation rules first. If any fail
     * (blank title, short description, HTML in the description, missing
     * requiredSkillIds, past deadline, ...) Spring returns 400 Bad Request
     * listing every error — this method doesn't run at all.
     *
     * Response: 201 Created + the project,
     *           400 Bad Request if validation fails or a required skill ID doesn't exist
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(projectService.createProject(request));
        } catch (IllegalArgumentException e) {
            // Unknown skill IDs in requiredSkillIds → 400 Bad Request
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * GET /api/v1/projects                 → all projects
     * GET /api/v1/projects?status=OPEN     → uses findByStatusWithTechStack
     * GET /api/v1/projects?ownerId=1       → uses findByOwnerId
     *
     * Spring converts "OPEN" to ProjectStatus.OPEN automatically.
     * An unknown value like ?status=DONE returns 400 Bad Request.
     */
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) Long ownerId) {

        if (status != null) {
            return ResponseEntity.ok(projectService.getProjectsByStatus(status));
        }
        if (ownerId != null) {
            return ResponseEntity.ok(projectService.getProjectsByOwner(ownerId));
        }
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    /**
     * GET /api/v1/projects/{id}
     * Response: 200 OK + the project, or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/v1/projects/{id}/members   (TICKET-016)
     * Response: 200 OK + list of members (id, developerId, developerName, role, joinedAt),
     *           or 404 Not Found if the project doesn't exist
     */
    @GetMapping("/{id}/members")
    public ResponseEntity<List<ProjectMemberResponse>> getProjectMembers(@PathVariable Long id) {
        return projectService.getProjectMembers(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/v1/projects/{projectId}/apply   (DC-63)
     * Request body: {"applicantDeveloperId": 2, "applicationMessage": "I'd like to help!"}
     *
     * The request is validated (@Valid) — invalid input returns 400 Bad Request.
     * The service is a stub for now: valid requests currently fail with
     * UnsupportedOperationException (500) until the logic is added in a later lecture.
     */
    @PostMapping("/{projectId}/apply")
    public ResponseEntity<Void> applyToProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectApplicationRequest request) {
        projectService.applyToProject(projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * DELETE /api/v1/projects/{id}
     * Response: 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
