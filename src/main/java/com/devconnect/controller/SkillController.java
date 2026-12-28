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
     * GET /api/v1/skills
     * Response: 200 OK + list of skills
     */
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    /**
     * POST /api/v1/skills
     * Request body: {"name": "Kubernetes"}
     * Response: 201 Created + the new skill with its ID
     */
    @PostMapping
    public ResponseEntity<Skill> addSkill(@RequestBody Map<String, String> body) {
        // Note: RuntimeException from service becomes 500. We fix this in Lecture 7.
        Skill created = skillService.addSkill(body.get("name"));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * DELETE /api/v1/skills/{id}
     * Response: 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return ResponseEntity.noContent().build();
    }
}
