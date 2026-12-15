package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectUpdateRequest;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * HTTP surface for projects. Mirrors {@link DeveloperController}: bind, delegate, choose a status.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * 201 CREATED; 404 NOT FOUND when {@code developerId} does not exist; 409 CONFLICT when that
     * developer already has a project with the same title.
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@RequestBody ProjectCreateRequest request) {
        ProjectResponse created = projectService.createProject(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** 200 OK with a summary per project; an empty list when there are none. */
    @GetMapping
    public ResponseEntity<List<ProjectSummaryResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    /**
     * Tech-stack search — the project module's equivalent of developer skill search.
     *
     * @param skill technology to match, without regard to case
     */
    @GetMapping("/search")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(projectService.getProjectsByTechSkill(skill));
    }

    /** 200 OK, or 404 NOT FOUND. */
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    /** Full update. 200 OK, 404 NOT FOUND, or 409 CONFLICT. */
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> replaceProject(@PathVariable Long id,
                                                          @RequestBody ProjectUpdateRequest request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    /** Partial update; omitted fields stay unchanged. 200 OK, 404 NOT FOUND, or 409 CONFLICT. */
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> patchProject(@PathVariable Long id,
                                                        @RequestBody ProjectPatchRequest request) {
        return ResponseEntity.ok(projectService.patchProject(id, request));
    }
}
