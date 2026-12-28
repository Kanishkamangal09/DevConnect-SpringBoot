package com.devconnect.service;

import com.devconnect.model.Skill;

import java.util.List;

/**
 * SkillService defines the business operations for the skill catalog.
 * The controller depends on this interface, not on any specific implementation.
 */
public interface SkillService {

    /**
     * Adds a new skill to the catalog and returns it with its generated ID.
     * @throws RuntimeException if the name is missing or blank
     * @throws IllegalStateException if a skill with this name already exists (case-insensitive)
     */
    Skill addSkill(String name);

    /**
     * Same as addSkill(name), with an optional category such as "Backend".
     */
    Skill addSkill(String name, String category);

    /**
     * Retrieves every skill in the catalog.
     */
    List<Skill> getAllSkills();

    /**
     * Retrieves skills in one category, e.g. "Backend".
     */
    List<Skill> getSkillsByCategory(String category);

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
}
