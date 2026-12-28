package com.devconnect.service.impl;

import com.devconnect.metrics.DevConnectMetrics;
import com.devconnect.model.Developer;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.service.DeveloperService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DeveloperServiceImpl now uses DeveloperRepository for all data operations.
 * No more in-memory HashMap — data is persisted to PostgreSQL.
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
    private final DevConnectMetrics metrics;

    // Constructor injection — Spring provides both beans
    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DevConnectMetrics metrics) {
        this.developerRepository = developerRepository;
        this.metrics = metrics;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        metrics.increment();
        return developerRepository.findAll();
        // Hibernate generates: SELECT * FROM developers
    }

    @Override
    public Optional<Developer> getDeveloperById(Long id) {
        metrics.increment();
        return developerRepository.findById(id);
        // Hibernate generates: SELECT * FROM developers WHERE id = ?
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

        // Business Rule 3 (TICKET-008): a developer can have at most 10 skills
        if (developer.getSkills().size() > MAX_SKILLS) {
            throw new RuntimeException("Cannot have more than 10 skills");
        }

        // Ignore any "id" sent in the request — the database assigns it.
        // (If an id were kept, save() would try to UPDATE instead of INSERT.)
        developer.setId(null);

        // save() generates INSERT INTO developers (...) VALUES (...)
        // Hibernate also calls the @PrePersist method to set createdAt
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
            existing.getSkills().addAll(updatedDeveloper.getSkills());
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
        // Hibernate generates: DELETE FROM developer_skills ... then DELETE FROM developers WHERE id = ?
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

        // The database does the sorting: SELECT ... ORDER BY UPPER(name) ASC|DESC
        // ignoreCase() makes "alice" and "Alice" sort together
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort byName = Sort.by(new Sort.Order(direction, "name").ignoreCase());

        return developerRepository.findAll(byName);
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
        developer.getSkills().addAll(skills);

        // Hibernate deletes the old rows in developer_skills and inserts the new ones
        developerRepository.save(developer);
        return Optional.of(new ArrayList<>(developer.getSkills()));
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
            .anyMatch(s -> s.equalsIgnoreCase(trimmedSkill));

        if (exists) {
            throw new IllegalStateException("Skill already exists: " + trimmedSkill);
        }

        developer.getSkills().add(trimmedSkill);

        // Hibernate inserts one new row into developer_skills
        developerRepository.save(developer);
        return Optional.of(new ArrayList<>(developer.getSkills()));
    }
}
