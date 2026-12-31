package com.devconnect.service;

import com.devconnect.dto.skill.CreateSkillRequest;
import com.devconnect.dto.skill.SkillResponse;
import com.devconnect.model.Skill;

import java.util.List;

/**
 * SkillService defines the business operations for the skill catalog.
 * The controller depends on this interface, not on any specific implementation.
 *
 * Methods used by the controller work with DTOs (DC-61).
 * findOrCreateSkill / findSkillsByIds return entities because other services
 * need real Skill rows to link to developers and projects.
 */
public interface SkillService {

    /**
     * Adds a new skill to the catalog (DC-61).
     * @throws IllegalStateException if a skill with this name already exists (case-insensitive)
     */
    SkillResponse addSkill(CreateSkillRequest request);

    /**
     * Adds a skill by name only (no category) — the original TICKET-007 operation.
     * @throws RuntimeException if the name is missing or blank
     * @throws IllegalStateException if a skill with this name already exists (case-insensitive)
     */
    SkillResponse addSkill(String name);

    /**
     * Retrieves every skill in the catalog.
     */
    List<SkillResponse> getAllSkills();

    /**
     * Retrieves skills in one category, e.g. "Backend".
     */
    List<SkillResponse> getSkillsByCategory(String category);

    /**
     * Removes a skill from the catalog.
     * @throws RuntimeException if no skill has this ID
     * @throws IllegalStateException if a developer or project still uses the skill
     */
    void deleteSkill(Long id);

    /**
     * Returns the existing skill with this name (case-insensitive),
     * or creates it if it doesn't exist yet.
     * Used when developers/projects are saved with skill names.
     */
    Skill findOrCreateSkill(String name);

    /**
     * Loads EXISTING catalog skills by ID.
     * @throws IllegalArgumentException if any ID is not in the catalog
     */
    List<Skill> findSkillsByIds(List<Long> skillIds);
}
