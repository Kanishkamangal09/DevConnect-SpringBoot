package com.devconnect.service;

import com.devconnect.model.Developer;

import java.util.List;
import java.util.Optional;

/**
 * DeveloperService defines the business operations for developer profiles.
 * The controller depends on this interface, not on any specific implementation.
 */
public interface DeveloperService {

    /**
     * Retrieves all developer profiles.
     */
    List<Developer> getAllDevelopers();

    /**
     * Retrieves a developer profile by ID.
     * Returns Optional.empty() if not found.
     */
    Optional<Developer> getDeveloperById(Long id);

    /**
     * Creates a new developer profile.
     * @throws DuplicateResourceException if email is already registered
     */
    Developer createDeveloper(Developer developer);

    /**
     * Fully replaces a developer profile.
     * @throws ResourceNotFoundException if developer does not exist
     */
    Developer updateDeveloper(Long id, Developer developer);

    /**
     * Deletes a developer profile.
     * @throws ResourceNotFoundException if developer does not exist
     */
    void deleteDeveloper(Long id);

    /**
     * Searches developers by skill (case-insensitive).
     */
    List<Developer> searchBySkill(String skill);

    /**
     * Searches developers by name fragment (case-insensitive).
     */
    List<Developer> searchByName(String name);

    /**
     * Retrieves all developers sorted by name (case-insensitive).
     * @param ascending true for A→Z, false for Z→A
     */
    List<Developer> getAllDevelopersSortedByName(boolean ascending);

    /**
     * Completely replaces a developer's skill list.
     * Returns the new skill list, or Optional.empty() if the developer does not exist.
     */
    Optional<List<String>> replaceDeveloperSkills(Long id, List<String> skills);

    /**
     * Adds one skill to a developer without removing existing ones.
     * Returns the updated skill list, or Optional.empty() if the developer does not exist.
     * @throws IllegalStateException if the developer already has the skill (case-insensitive)
     */
    Optional<List<String>> addSkillToDeveloper(Long id, String skill);

    /**
     * Adds EXISTING catalog skills (by their IDs) to a developer.
     * Skills the developer already has are skipped.
     * Returns the updated developer, or Optional.empty() if the developer does not exist.
     * @throws IllegalArgumentException if any skill ID is not in the catalog
     */
    Optional<Developer> addSkillsToDeveloper(Long developerId, List<Long> skillIds);
}