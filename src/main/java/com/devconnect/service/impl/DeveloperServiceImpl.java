package com.devconnect.service.impl;

import com.devconnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.dto.developer.DeveloperResponse;
import com.devconnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.metrics.DevConnectMetrics;
import com.devconnect.model.Developer;
import com.devconnect.model.Skill;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.service.DeveloperService;
import com.devconnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DeveloperServiceImpl uses DeveloperRepository for all data operations (PostgreSQL).
 *
 * Works with DTOs: CreateDeveloperRequest / UpdateDeveloperRequest in,
 * DeveloperResponse out. Entities are mapped to DTOs inside the transaction.
 *
 * This class:
 * - Enforces business rules (unique email, max 10 skills, no duplicate skills)
 * - Counts every call in DevConnectMetrics (TICKET-009)
 * - Has NO knowledge of HTTP (no ResponseEntity, no status codes)
 *
 * @Transactional(readOnly = true) on the class: every method runs in a read-only
 * transaction by default; methods that write override it with @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_SKILLS = 10;

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;
    private final DevConnectMetrics metrics;

    // Constructor injection — Spring provides all three beans
    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillService skillService,
                                DevConnectMetrics metrics) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
        this.metrics = metrics;
    }

    // -------------------------------------------------------------------------
    // Read
    // -------------------------------------------------------------------------

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        metrics.increment();
        // ONE query: developers + skills + memberships (JOIN FETCH) — no N+1
        return toResponses(developerRepository.findAllWithSkills());
    }

    @Override
    public Optional<DeveloperResponse> getDeveloperById(Long id) {
        metrics.increment();
        // ONE query thanks to @EntityGraph: developer + skills + memberships
        return developerRepository.findWithSkillsById(id).map(DeveloperResponse::from);
    }

    @Override
    public List<DeveloperResponse> searchBySkill(String skill) {
        metrics.increment();

        if (skill == null || skill.isBlank()) {
            // Call the repository directly — getAllDevelopers() would count twice
            return toResponses(developerRepository.findAllWithSkills());
        }
        return toResponses(developerRepository.findBySkillName(skill));
    }

    @Override
    public List<DeveloperResponse> searchByName(String name) {
        metrics.increment();

        if (name == null || name.isBlank()) {
            // Call the repository directly — getAllDevelopers() would count twice
            return toResponses(developerRepository.findAllWithSkills());
        }
        return toResponses(developerRepository.findByNameContainingIgnoreCase(name));
    }

    @Override
    public List<DeveloperResponse> getAllDevelopersSortedByName(boolean ascending) {
        metrics.increment();

        // The database does the sorting: SELECT ... ORDER BY LOWER(name) ASC|DESC
        // ignoreCase() makes "alice" and "Alice" sort together
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort byName = Sort.by(new Sort.Order(direction, "name").ignoreCase());

        // JOIN FETCH version: everything in ONE query
        return toResponses(developerRepository.findAllWithSkills(byName));
    }

    // -------------------------------------------------------------------------
    // Create
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        metrics.increment();

        // Business Rule 1: email must be unique (case-insensitive)
        if (developerRepository.findByEmailIgnoreCase(request.getEmail()).isPresent()) {
            throw new RuntimeException(
                "A developer with email '" + request.getEmail() + "' already exists"
            );
            // Note: In Lecture 7, we replace this generic RuntimeException
            // with a DuplicateResourceException that maps to 409 Conflict.
        }

        // Copy the validated request fields onto a new entity
        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGithubUsername(request.getGithubUsername());
        developer.setGithubUrl(request.getGithubUrl());
        developer.setLinkedinUrl(request.getLinkedinUrl());

        // Skills can be given two ways — both end up as real Skill rows:
        //   "skills":   ["Java", "Go"]  → names, found or created in the catalog
        //   "skillIds": [1, 3]          → IDs of EXISTING catalog skills (TICKET-015)
        List<Skill> linkedSkills = resolveSkillNames(
                request.getSkills() != null ? request.getSkills() : List.of());

        for (Skill skill : skillService.findSkillsByIds(request.getSkillIds())) {
            boolean alreadyLinked = linkedSkills.stream()
                .anyMatch(s -> s.getId().equals(skill.getId()));
            if (!alreadyLinked) {
                linkedSkills.add(skill);
            }
        }

        // Business Rule 2 (TICKET-008): a developer can have at most 10 skills
        // (checked on the final list, so names + IDs are counted together)
        if (linkedSkills.size() > MAX_SKILLS) {
            // @Transactional rolls back any skills created above
            throw new RuntimeException("Cannot have more than 10 skills");
        }
        developer.setSkills(linkedSkills);

        // save() generates INSERT INTO developers (...) and one
        // INSERT INTO developer_skills (developer_id, skill_id) per skill.
        // @PrePersist sets createdAt/updatedAt.
        Developer saved = developerRepository.save(developer);
        return DeveloperResponse.from(saved);
    }

    // -------------------------------------------------------------------------
    // Update
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, UpdateDeveloperRequest request) {
        metrics.increment();

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Developer not found with id: " + id));
                // Note: In Lecture 7, this becomes ResourceNotFoundException.

        // Apply only the non-null fields from the request.
        // This implements a partial update (PATCH semantics) even through a PUT endpoint.
        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            // If a new email is supplied, check for duplicates against OTHER developers
            boolean takenBySomeoneElse = developerRepository.findByEmailIgnoreCase(request.getEmail())
                    .filter(other -> !other.getId().equals(id))
                    .isPresent();
            if (takenBySomeoneElse) {
                throw new RuntimeException(
                    "A developer with email '" + request.getEmail() + "' already exists"
                );
            }
            developer.setEmail(request.getEmail());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getGithubUsername() != null) {
            developer.setGithubUsername(request.getGithubUsername());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubUrl(request.getGithubUrl());
        }
        if (request.getLinkedinUrl() != null) {
            developer.setLinkedinUrl(request.getLinkedinUrl());
        }
        if (request.getSkills() != null) {
            // A skills list in the request replaces the current skills
            developer.getSkills().clear();
            developer.getSkills().addAll(resolveSkillNames(request.getSkills()));
        }

        // No save() call needed: the entity is managed by JPA within the
        // @Transactional boundary. Hibernate detects the changes ("dirty checking")
        // and issues an UPDATE. flush() sends it now, so @PreUpdate refreshes
        // updatedAt BEFORE we build the response.
        developerRepository.flush();
        return DeveloperResponse.from(developer);
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void deleteDeveloper(Long id) {
        metrics.increment();

        if (!developerRepository.existsById(id)) {
            throw new RuntimeException("Developer not found with id: " + id);
        }
        developerRepository.deleteById(id);
        // Hibernate removes the developer's rows in developer_skills, their memberships,
        // their owned projects (cascade), then the developer row.
        // The Skill rows themselves stay in the catalog.
    }

    // -------------------------------------------------------------------------
    // Skills
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public Optional<List<String>> replaceDeveloperSkills(Long id, List<String> skills) {
        metrics.increment();

        Optional<Developer> found = developerRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = found.get();
        developer.getSkills().clear();
        developer.getSkills().addAll(resolveSkillNames(skills));

        // Hibernate deletes the old links in developer_skills and inserts the new ones
        developerRepository.save(developer);
        return Optional.of(skillNames(developer));
    }

    @Override
    @Transactional
    public Optional<List<String>> addSkillToDeveloper(Long id, String skill) {
        metrics.increment();

        Optional<Developer> found = developerRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }

        Developer developer = found.get();
        String trimmedSkill = skill.trim();

        boolean exists = developer.getSkills().stream()
            .anyMatch(s -> s.getName().equalsIgnoreCase(trimmedSkill));

        if (exists) {
            throw new IllegalStateException("Skill already exists: " + trimmedSkill);
        }

        developer.getSkills().add(skillService.findOrCreateSkill(trimmedSkill));

        // Hibernate inserts one new row into developer_skills (developer_id, skill_id)
        developerRepository.save(developer);
        return Optional.of(skillNames(developer));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponse> addSkillsToDeveloper(Long developerId, List<Long> skillIds) {
        metrics.increment();

        Optional<Developer> found = developerRepository.findById(developerId);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Developer developer = found.get();

        // Loads the skills and rejects unknown IDs (IllegalArgumentException)
        List<Skill> skills = skillService.findSkillsByIds(skillIds);

        // Add only skills the developer doesn't already have (no duplicate links)
        for (Skill skill : skills) {
            boolean alreadyHas = developer.getSkills().stream()
                .anyMatch(s -> s.getId().equals(skill.getId()));
            if (!alreadyHas) {
                developer.getSkills().add(skill);
            }
        }

        // Hibernate inserts one row into developer_skills per newly added skill
        Developer saved = developerRepository.save(developer);
        return Optional.of(DeveloperResponse.from(saved));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Converts entities to response DTOs (inside the current transaction). */
    private List<DeveloperResponse> toResponses(List<Developer> developers) {
        return developers.stream()
                .map(DeveloperResponse::from)
                .toList();
    }

    /**
     * Finds (or creates) a Skill row for each name.
     * Duplicates like "Java" and "java" are kept only once.
     */
    private List<Skill> resolveSkillNames(List<String> names) {
        List<Skill> result = new ArrayList<>();
        for (String name : names) {
            if (name == null || name.isBlank()) {
                continue;
            }
            boolean alreadyAdded = result.stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(name.trim()));
            if (!alreadyAdded) {
                result.add(skillService.findOrCreateSkill(name));
            }
        }
        return result;
    }

    /** Just the skill names, e.g. ["Java", "Python"]. */
    private List<String> skillNames(Developer developer) {
        return developer.getSkills().stream()
            .map(Skill::getName)
            .toList();
    }
}
