package com.devconnect.repository;

import com.devconnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SkillRepository provides all database operations for Skill entities.
 *
 * Inherited from JpaRepository:
 *   save()        → INSERT INTO skills ...
 *   findAll()     → SELECT * FROM skills
 *   findAllById() → SELECT * FROM skills WHERE id IN (...)
 *   deleteById()  → DELETE FROM skills WHERE id = ?
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    /**
     * Derived query: SELECT * FROM skills WHERE UPPER(name) = UPPER(?)
     * Used to find an existing skill so "java" and "Java" are the same row.
     */
    Optional<Skill> findByNameIgnoreCase(String name);

    /**
     * Derived query: SELECT * FROM skills WHERE category = ?
     * Used by GET /api/v1/skills?category=Backend
     */
    List<Skill> findByCategory(String category);

    /**
     * Derived query: SELECT COUNT(*) > 0 FROM skills WHERE UPPER(name) = UPPER(?)
     * A cheap "does this name exist?" check (doesn't load the whole row).
     */
    boolean existsByNameIgnoreCase(String name);
}
