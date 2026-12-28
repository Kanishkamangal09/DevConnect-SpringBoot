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
     */
    Skill addSkill(String name);

    /**
     * Retrieves every skill in the catalog.
     */
    List<Skill> getAllSkills();

    /**
     * Removes a skill from the catalog.
     * @throws RuntimeException if no skill has this ID
     */
    void deleteSkill(Long id);
}
