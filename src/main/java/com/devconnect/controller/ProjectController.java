package com.devconnect.controller;

import com.devconnect.dto.ProjectMemberResponse;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectStatus;
import com.devconnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * GET /api/v1/projects                 → all projects
     * GET /api/v1/projects?status=OPEN     → uses findByStatus
     * GET /api/v1/projects?ownerId=1       → uses findByOwnerId
     *
     * Spring converts "OPEN" to ProjectStatus.OPEN automatically.
     * An unknown value like ?status=DONE returns 400 Bad Request.
     */
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects(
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

    @GetMapping("/{id}")
    public ResponseEntity<Project> getProjectById(@PathVariable Long id) {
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

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        Project created = projectService.createProject(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}