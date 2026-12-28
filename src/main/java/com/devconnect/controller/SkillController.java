package com.devconnect.controller;

import com.devconnect.model.Skill;
import com.devconnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * SkillController exposes the skill catalog over HTTP.
 * All business logic lives in SkillService.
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
    public ResponseEntity<List<Skill>> getAllSkills(
            @RequestParam(required = false) String category) {

        if (category != null && !category.isBlank()) {
            return ResponseEntity.ok(skillService.getSkillsByCategory(category));
        }
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    /**
     * POST /api/v1/skills
     * Request body: {"name": "Kubernetes", "category": "DevOps"}   (category is optional)
     * Response: 201 Created + the new skill with its ID,
     *           or 409 Conflict if a skill with that name already exists
     */
    @PostMapping
    public ResponseEntity<Skill> addSkill(@RequestBody Map<String, String> body) {
        try {
            // Note: other RuntimeExceptions from the service become 500. We fix this in Lecture 7.
            Skill created = skillService.addSkill(body.get("name"), body.get("category"));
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
