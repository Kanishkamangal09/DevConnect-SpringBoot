package com.devconnect.service;

import com.devconnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.dto.developer.DeveloperResponse;
import com.devconnect.dto.developer.UpdateDeveloperRequest;

import java.util.List;
import java.util.Optional;

/**
 * DeveloperService defines the business operations for developer profiles.
 * The controller depends on this interface, not on any specific implementation.
 *
 * Inputs are request DTOs and outputs are DeveloperResponse DTOs, so JPA entities
 * never leave the service layer. Entities are converted to DTOs INSIDE the
 * transaction, while lazy relationships (skills, memberships) can still be loaded.
 */
public interface DeveloperService {

    /**
     * Retrieves all developer profiles.
     */
    List<DeveloperResponse> getAllDevelopers();

    /**
     * Retrieves a developer profile by ID.
     * Returns Optional.empty() if not found (the controller turns that into 404).
     */
    Optional<DeveloperResponse> getDeveloperById(Long id);

    /**
     * Creates a new developer profile.
     * Skills can be given by name (request.skills) and/or by catalog ID (request.skillIds).
     * @throws RuntimeException if the email is already registered or there are more than 10 skills
     * @throws IllegalArgumentException if a skill ID is not in the catalog
     */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    /**
     * Partially updates a developer profile: only the non-null fields of the request
     * are applied. If request.skills is given, it replaces the whole skill list.
     * @throws RuntimeException if the developer does not exist or the new email is taken
     */
    DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request);

    /**
     * Deletes a developer profile.
     * @throws RuntimeException if the developer does not exist
     */
    void deleteDeveloper(Long id);

    /**
     * Searches developers by skill (case-insensitive).
     */
    List<DeveloperResponse> searchBySkill(String skill);

    /**
     * Searches developers by name fragment (case-insensitive).
     */
    List<DeveloperResponse> searchByName(String name);

    /**
     * Retrieves all developers sorted by name (case-insensitive).
     * @param ascending true for A→Z, false for Z→A
     */
    List<DeveloperResponse> getAllDevelopersSortedByName(boolean ascending);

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
    Optional<DeveloperResponse> addSkillsToDeveloper(Long developerId, List<Long> skillIds);
}
