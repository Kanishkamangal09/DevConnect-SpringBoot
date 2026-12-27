package com.devconnect.controller;

import com.devconnect.model.Developer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * DeveloperController handles all HTTP requests for developer profiles.
 *
 * NOTE: This controller currently contains business logic and data storage.
 * In Lecture 3, we will extract business logic into DeveloperService.
 * In Lecture 4, we will replace the in-memory store with a real database.
 */
@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    // ─── In-Memory Storage ────────────────────────────────────────
    // ConcurrentHashMap is thread-safe — safe for concurrent requests
    // AtomicLong is thread-safe for ID generation
    // WARNING: All data is lost when the server restarts!
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    // ─── GET All Developers ───────────────────────────────────────

    /**
     * GET /api/v1/developers
     * GET /api/v1/developers?sort=name&order=asc|desc
     * Returns all developer profiles, optionally sorted by name.
     *
     * @param sort  Optional field to sort by (only "name" is supported)
     * @param order Sort direction: "asc" (default) or "desc"
     * Response: 200 OK + JSON array of developers, or 400 Bad Request for invalid sort/order
     */
    @GetMapping
    public ResponseEntity<List<Developer>> getAllDevelopers(
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "asc") String order) {

        List<Developer> developers = new ArrayList<>(developerStore.values());

        if (sort != null) {
            if (!sort.equalsIgnoreCase("name")) {
                return ResponseEntity.badRequest().build();
            }
            if (!order.equalsIgnoreCase("asc") && !order.equalsIgnoreCase("desc")) {
                return ResponseEntity.badRequest().build();
            }

            // Case-insensitive so "alice" and "Alice" sort together; null names go last
            Comparator<Developer> byName = Comparator.comparing(
                    Developer::getName,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

            if (order.equalsIgnoreCase("desc")) {
                byName = byName.reversed();
            }
            developers.sort(byName);
        }

        return ResponseEntity.ok(developers);
    }

    // ─── GET Developer by ID ──────────────────────────────────────

    /**
     * GET /api/v1/developers/{id}
     * Returns a single developer profile by their ID.
     *
     * @param id The developer's ID from the URL path
     *           Response: 200 OK + developer, or 404 Not Found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Developer> getDeveloperById(@PathVariable Long id) {
        Developer developer = developerStore.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(developer);
    }

    // ─── POST Create Developer ────────────────────────────────────

    /**
     * POST /api/v1/developers
     * Creates a new developer profile.
     *
     * @param developer The developer data from the request body (JSON)
     *                  Response: 201 Created + the created developer with generated
     *                  ID
     */
    @PostMapping
    public ResponseEntity<Developer> createDeveloper(@RequestBody Developer developer) {
        // Check for duplicate email
        boolean emailExists = developerStore.values().stream()
                .anyMatch(d -> d.getEmail() != null &&
                        d.getEmail().equalsIgnoreCase(developer.getEmail()));

        if (emailExists) {
            // 409 Conflict — duplicate resource
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        // Assign ID and timestamp
        long id = idCounter.getAndIncrement();
        developer.setId(id);
        developer.setCreatedAt(LocalDateTime.now());

        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<>());
        }

        developerStore.put(id, developer);

        // 201 Created — resource was created successfully
        return ResponseEntity.status(HttpStatus.CREATED).body(developer);
    }

    // ─── PUT Update Developer (Full Replace) ─────────────────────

    /**
     * PUT /api/v1/developers/{id}
     * Replaces an entire developer profile.
     * All fields must be provided — missing fields are set to null.
     *
     * @param id               The developer's ID from the URL path
     * @param updatedDeveloper The replacement data from the request body
     *                         Response: 200 OK + updated developer, or 404 Not
     *                         Found
     */
    @PutMapping("/{id}")
    public ResponseEntity<Developer> updateDeveloper(
            @PathVariable Long id,
            @RequestBody Developer updatedDeveloper) {

        if (!developerStore.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        // Preserve the ID and creation timestamp
        Developer existing = developerStore.get(id);
        updatedDeveloper.setId(id);
        updatedDeveloper.setCreatedAt(existing.getCreatedAt());

        developerStore.put(id, updatedDeveloper);

        return ResponseEntity.ok(updatedDeveloper);
    }

    // ─── PATCH Update Developer (Partial) ────────────────────────

    /**
     * PATCH /api/v1/developers/{id}
     * Updates only the provided fields. Absent fields remain unchanged.
     *
     * @param id      The developer's ID from the URL path
     * @param updates A map of field names to new values
     *                Response: 200 OK + updated developer, or 404 Not Found
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Developer> patchDeveloper(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {

        Developer developer = developerStore.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        // Apply only the fields that were provided
        if (updates.containsKey("name")) {
            developer.setName((String) updates.get("name"));
        }
        if (updates.containsKey("bio")) {
            developer.setBio((String) updates.get("bio"));
        }
        if (updates.containsKey("githubUrl")) {
            developer.setGithubUrl((String) updates.get("githubUrl"));
        }
        if (updates.containsKey("linkedinUrl")) {
            developer.setLinkedinUrl((String) updates.get("linkedinUrl"));
        }

        return ResponseEntity.ok(developer);
    }

    // ─── DELETE Developer ─────────────────────────────────────────

    /**
     * DELETE /api/v1/developers/{id}
     * Deletes a developer profile.
     *
     * Response: 204 No Content (success), or 404 Not Found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDeveloper(@PathVariable Long id) {
        if (!developerStore.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }

        developerStore.remove(id);

        // 204 No Content — success, nothing to return
        return ResponseEntity.noContent().build();
    }

    // ─── GET Search Developers ────────────────────────────────────

    /**
     * GET /api/v1/developers/search
     * Searches developers by skill and/or name.
     *
     * @param skill Optional skill to filter by (case-insensitive)
     * @param name  Optional name fragment to filter by (case-insensitive)
     *              Response: 200 OK + filtered list of developers
     *
     *              Example: GET /api/v1/developers/search?skill=Java&name=riya
     */
    @GetMapping("/search")
    public ResponseEntity<List<Developer>> searchDevelopers(
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String name) {

        List<Developer> results = new ArrayList<>(developerStore.values());

        // Filter by skill if provided
        if (skill != null && !skill.isBlank()) {
            results = results.stream()
                    .filter(d -> d.getSkills() != null &&
                            d.getSkills().stream()
                                    .anyMatch(s -> s.equalsIgnoreCase(skill)))
                    .collect(Collectors.toList());
        }

        // Filter by name if provided
        if (name != null && !name.isBlank()) {
            String nameLower = name.toLowerCase();
            results = results.stream()
                    .filter(d -> d.getName() != null &&
                            d.getName().toLowerCase().contains(nameLower))
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(results);
    }

    // ─── GET Developer Skills ─────────────────────────────────────

    /**
     * GET /api/v1/developers/{id}/skills
     * Returns just the skills list for a developer.
     */
    @GetMapping("/{id}/skills")
    public ResponseEntity<List<String>> getDeveloperSkills(@PathVariable Long id) {
        Developer developer = developerStore.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        List<String> skills = developer.getSkills() != null
                ? developer.getSkills()
                : new ArrayList<>();

        return ResponseEntity.ok(skills);
    }

    // ─── PATCH Replace Developer Skills ──────────────────────────

    /**
     * PATCH /api/v1/developers/{id}/skills
     * Completely replaces the developer's skill list.
     *
     * Request body: {"skills": ["Java", "Python"]}
     * Response: 200 OK + new skills list, 400 Bad Request if "skills" is missing,
     *           or 404 Not Found
     */
    @PatchMapping("/{id}/skills")
    public ResponseEntity<List<String>> replaceSkills(
            @PathVariable Long id,
            @RequestBody Map<String, List<String>> body) {

        Developer developer = developerStore.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        List<String> newSkills = body.get("skills");
        if (newSkills == null) {
            return ResponseEntity.badRequest().build();
        }

        // Copy so the stored developer doesn't share the request's list
        developer.setSkills(new ArrayList<>(newSkills));

        return ResponseEntity.ok(developer.getSkills());
    }

    // ─── POST Add a Single Skill ──────────────────────────────────

    /**
     * POST /api/v1/developers/{id}/skills
     * Adds one skill without replacing the existing ones.
     *
     * Request body: {"skill": "Kubernetes"}
     * Response: 201 Created + updated skills list,
     *           400 Bad Request if "skill" is missing or blank,
     *           404 Not Found, or 409 Conflict if the skill already exists (case-insensitive)
     */
    @PostMapping("/{id}/skills")
    public ResponseEntity<List<String>> addSkill(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        Developer developer = developerStore.get(id);

        if (developer == null) {
            return ResponseEntity.notFound().build();
        }

        String skill = body.get("skill");
        if (skill == null || skill.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String trimmedSkill = skill.trim();

        // A PUT without "skills" can leave this null
        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<>());
        }

        boolean exists = developer.getSkills().stream()
            .anyMatch(s -> s.equalsIgnoreCase(trimmedSkill));

        if (exists) {
            // 409 Conflict — skill is already on the profile
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        developer.getSkills().add(trimmedSkill);

        return ResponseEntity.status(HttpStatus.CREATED).body(developer.getSkills());
    }
}
