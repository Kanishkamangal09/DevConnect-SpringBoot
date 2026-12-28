package com.devconnect.controller;

import com.devconnect.model.Developer;
import com.devconnect.model.Skill;
import com.devconnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * DeveloperController handles HTTP layer only.
 * All business logic lives in DeveloperService.
 *
 * Controller responsibilities:
 *   1. Parse request data (path variables, request body, query params)
 *   2. Call the appropriate service method
 *   3. Map service results to HTTP responses (status codes, body)
 *   4. Handle exceptions from the service layer (in Lecture 7)
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    // ─── Dependency Injection ──────────────────────────────────────
    // We depend on the INTERFACE, not the implementation.
    // Spring will inject DeveloperServiceImpl because it's the only
    // class that implements DeveloperService and is annotated @Service.
    private final DeveloperService developerService;

    // Constructor injection — Spring calls this and provides the bean
    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    // ─── GET All (optionally sorted) ──────────────────────────────

    /**
     * GET /api/v1/developers
     * GET /api/v1/developers?sort=name&order=asc|desc   (TICKET-006)
     *
     * Response: 200 OK + list, or 400 Bad Request for an unsupported sort/order
     */
    @GetMapping
    public ResponseEntity<List<Developer>> getAllDevelopers(
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String order) {

        if (sort == null) {
            return ResponseEntity.ok(developerService.getAllDevelopers());
        }

        // Validating query parameters is an HTTP concern, so it stays in the controller
        if (!sort.equalsIgnoreCase("name")) {
            return ResponseEntity.badRequest().build();
        }
        if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
            return ResponseEntity.badRequest().build();
        }

        boolean ascending = order.equalsIgnoreCase("asc");
        return ResponseEntity.ok(developerService.getAllDevelopersSortedByName(ascending));
    }

    // ─── GET by ID ────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id) {
        return developerService.getDeveloperById(id)
            .map(ResponseEntity::ok)            // if found → 200 OK
            .orElse(ResponseEntity.notFound().build()); // if empty → 404
    }

    // ─── POST Create ──────────────────────────────────────────────

    /**
     * POST /api/v1/developers
     * Skills can be given by name, by catalog ID, or both (TICKET-015):
     *   {"name": "Riya", "email": "riya@x.com", "skills": ["Java"], "skillIds": [3, 4]}
     *
     * Response: 201 Created + the developer with all linked skills,
     *           400 Bad Request if a skill ID isn't in the catalog
     */
    @PostMapping
    public ResponseEntity<Developer> createDeveloper(@RequestBody Developer developer) {
        try {
            // Note: other RuntimeExceptions from the service become 500. We fix this in Lecture 7.
            Developer created = developerService.createDeveloper(developer);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            // Unknown skill IDs → 400 Bad Request
            return ResponseEntity.badRequest().build();
        }
    }

    // ─── PUT Update ───────────────────────────────────────────────

    @PutMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(
            @PathVariable Long id,
            @RequestBody Developer developer) {
        Developer updated = developerService.updateDeveloper(id, developer);
        return ResponseEntity.ok(updated);
    }

    // ─── DELETE ───────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(@PathVariable Long id) {
        developerService.deleteDeveloper(id);
        return ResponseEntity.noContent().build();
    }

    // ─── GET Search ───────────────────────────────────────────────

    @GetMapping("/search")
    public ResponseEntity<List<Developer>> search(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String name) {

        List<Developer> results;

        if (skill != null && !skill.isBlank()) {
            results = developerService.searchBySkill(skill);
        } else if (name != null && !name.isBlank()) {
            results = developerService.searchByName(name);
        } else {
            results = developerService.getAllDevelopers();
        }

        return ResponseEntity.ok(results);
    }

    // ─── GET Developer Skills ─────────────────────────────────────

    /**
     * GET /api/v1/developers/{id}/skills
     * Response: 200 OK + list of skill names, or 404 Not Found
     */
    @GetMapping("/{id}/skills")
    public ResponseEntity<List<String>> getDeveloperSkills(@PathVariable Long id) {
        return developerService.getDeveloperById(id)
            .map(d -> d.getSkills().stream().map(Skill::getName).toList())  // Skill → "Java"
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // ─── PATCH Replace Developer Skills (TICKET-004) ──────────────

    /**
     * PATCH /api/v1/developers/{id}/skills
     * Request body: {"skills": ["Java", "Python"]}
     *
     * Response: 200 OK + new skills list, 400 Bad Request if "skills" is missing,
     *           or 404 Not Found
     */
    @PatchMapping("/{id}/skills")
    public ResponseEntity<List<String>> replaceSkills(
            @PathVariable Long id,
            @RequestBody Map<String, List<String>> body) {

        List<String> newSkills = body.get("skills");
        if (newSkills == null) {
            return ResponseEntity.badRequest().build();
        }

        return developerService.replaceDeveloperSkills(id, newSkills)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // ─── POST Add a Single Skill (TICKET-005) ─────────────────────

    /**
     * POST /api/v1/developers/{id}/skills
     * Request body: {"skill": "Kubernetes"}
     *
     * Response: 201 Created + updated skills list,
     *           400 Bad Request if "skill" is missing or blank,
     *           404 Not Found, or 409 Conflict if the skill already exists (case-insensitive)
     */
    @PostMapping("/{id}/skills")
    public ResponseEntity<List<String>> addSkill(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String skill = body.get("skill");
        if (skill == null || skill.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            return developerService.addSkillToDeveloper(id, skill)
                .map(skills -> ResponseEntity.status(HttpStatus.CREATED).body(skills))
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            // Service reports a duplicate skill → 409 Conflict
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // ─── POST Add Existing Skills by ID ───────────────────────────

    /**
     * POST /api/v1/developers/{id}/skills/by-ids
     * Request body: {"skillIds": [1, 3]}   (IDs from GET /api/v1/skills)
     *
     * Response: 200 OK + updated developer (skills already on the profile are skipped),
     *           400 Bad Request if "skillIds" is missing/empty or an ID isn't in the catalog,
     *           or 404 Not Found if the developer doesn't exist
     */
    @PostMapping("/{id}/skills/by-ids")
    public ResponseEntity<Developer> addSkillsByIds(
            @PathVariable Long id,
            @RequestBody Map<String, List<Long>> body) {

        List<Long> skillIds = body.get("skillIds");
        if (skillIds == null || skillIds.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        try {
            return developerService.addSkillsToDeveloper(id, skillIds)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            // Service reports unknown skill IDs → 400 Bad Request
            return ResponseEntity.badRequest().build();
        }
    }
}
