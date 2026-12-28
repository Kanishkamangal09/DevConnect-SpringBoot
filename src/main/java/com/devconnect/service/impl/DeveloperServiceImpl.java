package com.devconnect.service.impl;

import com.devconnect.metrics.DevConnectMetrics;
import com.devconnect.model.Developer;
import com.devconnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * DeveloperServiceImpl implements all business logic for developer profiles.
 *
 * This class:
 * - Enforces business rules (duplicate email prevention, max 10 skills)
 * - Manages the in-memory data store (temporary — replaced by JPA in Lecture 4)
 * - Counts every call in DevConnectMetrics
 * - Has NO knowledge of HTTP (no HttpServletRequest, no ResponseEntity)
 */
@Service  // ← Registers this class as a Spring bean in the service layer
public class DeveloperServiceImpl implements DeveloperService {

    private static final int MAX_SKILLS = 10;

    // Temporary in-memory store — replaced by JPA in Lecture 4
    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    // Shared API-call counter (TICKET-009)
    private final DevConnectMetrics metrics;

    // Constructor injection — Spring provides the DevConnectMetrics bean
    public DeveloperServiceImpl(DevConnectMetrics metrics) {
        this.metrics = metrics;
    }

    @Override
    public List<Developer> getAllDevelopers() {
        metrics.increment();
        return new ArrayList<>(developerStore.values());
    }

    @Override
    public Optional<Developer> getDeveloperById(Long id) {
        metrics.increment();
        return Optional.ofNullable(developerStore.get(id));
    }

    @Override
    public Developer createDeveloper(Developer developer) {
        metrics.increment();

        // Business Rule 1: Email must be unique
        boolean emailTaken = developerStore.values().stream()
            .anyMatch(d -> d.getEmail() != null &&
                          d.getEmail().equalsIgnoreCase(developer.getEmail()));

        if (emailTaken) {
            // We throw a RuntimeException for now.
            // In Lecture 7, we will create proper custom exceptions.
            throw new RuntimeException("Email already registered: " + developer.getEmail());
        }

        // Business Rule 2: Skills list should never be null
        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<>());
        }

        // Business Rule 3 (TICKET-008): A developer can have at most 10 skills
        if (developer.getSkills().size() > MAX_SKILLS) {
            throw new RuntimeException("Cannot have more than 10 skills");
        }

        // Assign ID and creation timestamp
        developer.setId(idCounter.getAndIncrement());
        developer.setCreatedAt(LocalDateTime.now());

        developerStore.put(developer.getId(), developer);
        return developer;
    }

    @Override
    public Developer updateDeveloper(Long id, Developer updatedDeveloper) {
        metrics.increment();

        if (!developerStore.containsKey(id)) {
            throw new RuntimeException("Developer not found with id: " + id);
        }

        Developer existing = developerStore.get(id);

        // Preserve immutable fields
        updatedDeveloper.setId(id);
        updatedDeveloper.setCreatedAt(existing.getCreatedAt());

        developerStore.put(id, updatedDeveloper);
        return updatedDeveloper;
    }

    @Override
    public void deleteDeveloper(Long id) {
        metrics.increment();

        if (!developerStore.containsKey(id)) {
            throw new RuntimeException("Developer not found with id: " + id);
        }
        developerStore.remove(id);
    }

    @Override
    public List<Developer> searchBySkill(String skill) {
        metrics.increment();

        if (skill == null || skill.isBlank()) {
            // Read the store directly — calling getAllDevelopers() would count twice
            return new ArrayList<>(developerStore.values());
        }
        return developerStore.values().stream()
            .filter(d -> d.getSkills() != null &&
                         d.getSkills().stream()
                          .anyMatch(s -> s.equalsIgnoreCase(skill)))
            .collect(Collectors.toList());
    }

    @Override
    public List<Developer> searchByName(String name) {
        metrics.increment();

        if (name == null || name.isBlank()) {
            // Read the store directly — calling getAllDevelopers() would count twice
            return new ArrayList<>(developerStore.values());
        }
        String nameLower = name.toLowerCase();
        return developerStore.values().stream()
            .filter(d -> d.getName() != null &&
                         d.getName().toLowerCase().contains(nameLower))
            .collect(Collectors.toList());
    }

    @Override
    public List<Developer> getAllDevelopersSortedByName(boolean ascending) {
        metrics.increment();

        // Case-insensitive so "alice" and "Alice" sort together; null names go last
        Comparator<Developer> byName = Comparator.comparing(
                Developer::getName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

        if (!ascending) {
            byName = byName.reversed();
        }

        return developerStore.values().stream()
            .sorted(byName)
            .collect(Collectors.toList());
    }

    @Override
    public Optional<List<String>> replaceDeveloperSkills(Long id, List<String> skills) {
        metrics.increment();

        Developer developer = developerStore.get(id);
        if (developer == null) {
            return Optional.empty();
        }

        // Copy so the stored developer doesn't share the caller's list
        developer.setSkills(new ArrayList<>(skills));
        return Optional.of(developer.getSkills());
    }

    @Override
    public Optional<List<String>> addSkillToDeveloper(Long id, String skill) {
        metrics.increment();

        Developer developer = developerStore.get(id);
        if (developer == null) {
            return Optional.empty();
        }

        // A PUT without "skills" can leave this null
        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<>());
        }

        String trimmedSkill = skill.trim();
        boolean exists = developer.getSkills().stream()
            .anyMatch(s -> s.equalsIgnoreCase(trimmedSkill));

        if (exists) {
            throw new IllegalStateException("Skill already exists: " + trimmedSkill);
        }

        developer.getSkills().add(trimmedSkill);
        return Optional.of(developer.getSkills());
    }
}
