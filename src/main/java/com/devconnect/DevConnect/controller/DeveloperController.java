package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperUpdateRequest;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.service.DeveloperService;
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
 * HTTP surface for developer profiles.
 *
 * <p>These methods do three things only: bind the request, delegate to a service, and choose a
 * status code. Persistence, mapping and validation of business rules all sit behind the service
 * interface. Missing records and uniqueness clashes surface as exceptions that carry their own
 * status, which is why no method here looks up a record just to branch on its absence.</p>
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;
    private final ProjectService projectService;

    public DeveloperController(DeveloperService developerService, ProjectService projectService) {
        this.developerService = developerService;
        this.projectService = projectService;
    }

    /** 201 CREATED, or 409 CONFLICT when the email or phone number is taken. */
    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(@RequestBody DeveloperCreateRequest request) {
        DeveloperResponse created = developerService.createDeveloper(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** 200 OK with a summary per developer; an empty list when there are none. */
    @GetMapping
    public ResponseEntity<List<DeveloperSummaryResponse>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    /**
     * Skill search. Declared before {@code /{id}} in this class for readability; Spring matches the
     * literal path first regardless of order.
     *
     * @param skill skill to match, without regard to case
     */
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperSummaryResponse>> getDevelopersBySkill(@RequestParam String skill) {
        return ResponseEntity.ok(developerService.getDevelopersBySkill(skill));
    }

    /** 200 OK, or 404 NOT FOUND. */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperById(id));
    }

    /** Full update. 200 OK, 404 NOT FOUND, or 409 CONFLICT. */
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @RequestBody DeveloperUpdateRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    /** Partial update; omitted fields stay unchanged. 200 OK, 404 NOT FOUND, or 409 CONFLICT. */
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> patchDeveloper(@PathVariable Long id,
                                                            @RequestBody DeveloperPatchRequest request) {
        return ResponseEntity.ok(developerService.patchDeveloper(id, request));
    }

    /**
     * Projects owned by this developer, over the entity relationship. 200 OK with a possibly empty
     * list, or 404 NOT FOUND when the developer does not exist.
     */
    @GetMapping("/{id}/projects")
    public ResponseEntity<List<ProjectSummaryResponse>> getProjectsByDeveloper(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectsByDeveloperId(id));
    }
}
