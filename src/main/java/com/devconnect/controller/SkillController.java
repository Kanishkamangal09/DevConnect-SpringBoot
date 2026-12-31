package com.devconnect.controller;

import com.devconnect.dto.skill.CreateSkillRequest;
import com.devconnect.dto.skill.SkillResponse;
import com.devconnect.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SkillController exposes the skill catalog over HTTP.
 * All business logic lives in SkillService. Requests and responses use DTOs (DC-61).
 */
@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    // Constructor injection — Spring provides SkillServiceImpl
    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /**
     * GET /api/v1/skills                    → all skills
     * GET /api/v1/skills?category=Backend   → only skills in that category
     * Response: 200 OK + list of skills
     */
    @GetMapping
    public ResponseEntity<List<SkillResponse>> getAllSkills(
            @RequestParam(required = false) String category) {

        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(skillService.getSkillsByCategory(category));
        }
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    /**
     * POST /api/v1/skills
     * Request body: {"name": "Kubernetes", "category": "DevOps", "description": "..."}
     *
     * @Valid checks CreateSkillRequest's annotations BEFORE this method runs:
     * a blank name/category or a description over 500 characters → 400 Bad Request.
     *
     * Response: 201 Created + the new skill,
     *           400 Bad Request if validation fails,
     *           409 Conflict if a skill with that name already exists
     */
    @PostMapping
    public ResponseEntity<SkillResponse> addSkill(@Valid @RequestBody CreateSkillRequest request) {
        try {
            SkillResponse created = skillService.addSkill(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    /**
     * DELETE /api/v1/skills/{id}
     * Response: 204 No Content,
     *           or 409 Conflict if a developer or project still uses the skill
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long id) {
        try {
            skillService.deleteSkill(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
