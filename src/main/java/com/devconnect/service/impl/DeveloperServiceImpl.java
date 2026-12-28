package com.devconnect.service.impl;

import com.devconnect.metrics.DevConnectMetrics;
import com.devconnect.model.Developer;
import com.devconnect.model.Skill;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.repository.SkillRepository;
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
 * Skills are now real Skill rows (Many-to-Many), not plain text.
 * Requests still send skill NAMES; this class turns each name into the matching
 * Skill row (creating it if needed) via SkillService.findOrCreateSkill().
 *
 * This class:
 * - Enforces business rules (unique email, max 10 skills, no duplicate skills)
 * - Counts every call in DevConnectMetrics (TICKET-009)
 * - Has NO knowledge of HTTP (no ResponseEntity, no status codes)
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_SKILLS = 10;

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final SkillService skillService;
    private final DevConnectMetrics metrics;

    // Constructor injection — Spring provides all four beans
    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository,
                                SkillService skillService,
                                DevConnectMetrics metrics) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.skillService = skillService;
        this.metrics = metrics;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        metrics.increment();
        return developerRepository.findAllWithSkills();
        // ONE query: SELECT DISTINCT d.*, s.* FROM developers d
        //            LEFT JOIN developer_skills ... LEFT JOIN skills s ...
        // (findAll() would run 1 query + 1 more per developer for skills — the N+1 problem)
    }

    @Override
    public Optional<Developer> getDeveloperById(Long id) {
        metrics.increment();
        return developerRepository.findWithSkillsById(id);
        // ONE query thanks to @EntityGraph: developer + skills joined together
    }

    @Override
    @Transactional
    public Developer createDeveloper(Developer developer) {
        metrics.increment();

        // Business Rule 1: email must be unique
        if (developerRepository.findByEmailIgnoreCase(developer.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered: " + developer.getEmail());
        }

        // Business Rule 2: skills list should never be null
        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<>());
        }

        // The request can give skills two ways — both end up as real Skill rows:
        //   "skills":   ["Java", "Go"]  → names, found or created in the catalog
        //   "skillIds": [1, 3]          → IDs of EXISTING catalog skills (TICKET-015)
        List<Skill> linkedSkills = new ArrayList<>(resolveSkills(developer.getSkills()));

        List<Long> skillIds = developer.getSkillIds() != null ? developer.getSkillIds() : List.of();
        for (Skill skill : findExistingSkills(skillIds)) {
            boolean alreadyLinked = linkedSkills.stream()
                .anyMatch(s -> s.getId().equals(skill.getId()));
            if (!alreadyLinked) {
                linkedSkills.add(skill);
            }
        }

        // Business Rule 3 (TICKET-008): a developer can have at most 10 skills
        // (checked on the final list, so names + IDs are counted together)
        if (linkedSkills.size() > MAX_SKILLS) {
            // @Transactional rolls back any skills created above
            throw new RuntimeException("Cannot have more than 10 skills");
        }

        developer.setSkills(linkedSkills);

        // Ignore any "id" sent in the request — the database assigns it.
        // (If an id were kept, save() would try to UPDATE instead of INSERT.)
        developer.setId(null);

        // save() generates INSERT INTO developers (...) and one
        // INSERT INTO developer_skills (developer_id, skill_id) per skill
        return developerRepository.save(developer);
    }

    @Override
    @Transactional
    public Developer updateDeveloper(Long id, Developer updatedDeveloper) {
        metrics.increment();

        // Load the existing row, then copy the new values onto it.
        // This keeps createdAt intact and lets @PreUpdate set updatedAt.
        Developer existing = developerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Developer not found: " + id));

        existing.setName(updatedDeveloper.getName());
        existing.setEmail(updatedDeveloper.getEmail());
        existing.setBio(updatedDeveloper.getBio());
        existing.setGithubUrl(updatedDeveloper.getGithubUrl());
        existing.setLinkedinUrl(updatedDeveloper.getLinkedinUrl());

        existing.getSkills().clear();
        if (updatedDeveloper.getSkills() != null) {
            existing.getSkills().addAll(resolveSkills(updatedDeveloper.getSkills()));
        }

        // save() on an existing entity generates: UPDATE developers SET ... WHERE id = ?
        return developerRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteDeveloper(Long id) {
        metrics.increment();

        if (!developerRepository.existsById(id)) {
            throw new RuntimeException("Developer not found: " + id);
        }
        developerRepository.deleteById(id);
        // Hibernate removes the developer's rows in developer_skills, deletes their
        // owned projects (cascade = ALL on ownedProjects), then the developer row.
        // The Skill rows themselves stay in the catalog.
    }

    @Override
    public List<Developer> searchBySkill(String skill) {
        metrics.increment();

        if (skill == null || skill.isBlank()) {
            // Call the repository directly — getAllDevelopers() would count twice
            return developerRepository.findAll();
        }
        return developerRepository.findBySkillName(skill);
    }

    @Override
    public List<Developer> searchByName(String name) {
        metrics.increment();

        if (name == null || name.isBlank()) {
            // Call the repository directly — getAllDevelopers() would count twice
            return developerRepository.findAll();
        }
        return developerRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public List<Developer> getAllDevelopersSortedByName(boolean ascending) {
        metrics.increment();

        // The database does the sorting: SELECT ... ORDER BY LOWER(name) ASC|DESC
        // ignoreCase() makes "alice" and "Alice" sort together
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort byName = Sort.by(new Sort.Order(direction, "name").ignoreCase());

        // JOIN FETCH version: developers + skills in ONE query (findAll(Sort) ran 1 + N)
        return developerRepository.findAllWithSkills(byName);
    }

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
    public Optional<Developer> addSkillsToDeveloper(Long developerId, List<Long> skillIds) {
        metrics.increment();

        Optional<Developer> found = developerRepository.findById(developerId);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Developer developer = found.get();
        List<Skill> skills = findExistingSkills(skillIds);

        // Add only skills the developer doesn't already have (no duplicate links)
        for (Skill skill : skills) {
            boolean alreadyHas = developer.getSkills().stream()
                .anyMatch(s -> s.getId().equals(skill.getId()));
            if (!alreadyHas) {
                developer.getSkills().add(skill);
            }
        }

        // Hibernate inserts one row into developer_skills per newly added skill
        return Optional.of(developerRepository.save(developer));
    }

    // ─── Helpers ──────────────────────────────────────────────────

    /**
     * Loads existing catalog skills by ID.
     * findAllById generates: SELECT * FROM skills WHERE id IN (?, ?, ...)
     * @throws IllegalArgumentException if any ID is not in the catalog
     */
    private List<Skill> findExistingSkills(List<Long> skillIds) {
        if (skillIds.isEmpty()) {
            return List.of();
        }

        List<Skill> skills = skillRepository.findAllById(skillIds);

        // findAllById silently skips IDs that don't exist — report them instead
        List<Long> missingIds = skillIds.stream()
            .filter(id -> skills.stream().noneMatch(s -> s.getId().equals(id)))
            .distinct()
            .toList();
        if (!missingIds.isEmpty()) {
            throw new IllegalArgumentException("Skill IDs not found: " + missingIds);
        }
        return skills;
    }

    /**
     * Turns the skills from a JSON request (which only carry a name)
     * into real Skill rows from the database.
     */
    private List<Skill> resolveSkills(List<Skill> requested) {
        List<String> names = new ArrayList<>();
        for (Skill s : requested) {
            if (s == null || s.getName() == null || s.getName().isBlank()) {
                throw new RuntimeException("Every skill needs a name");
            }
            names.add(s.getName());
        }
        return resolveSkillNames(names);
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
