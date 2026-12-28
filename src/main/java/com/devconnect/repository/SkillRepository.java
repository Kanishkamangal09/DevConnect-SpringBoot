package com.devconnect.repository;

import com.devconnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * SkillRepository provides all database operations for Skill entities.
 *
 * Inherited from JpaRepository:
 *   save()       → INSERT INTO skills ...
 *   findAll()    → SELECT * FROM skills
 *   existsById() → SELECT COUNT(*) FROM skills WHERE id = ?
 *   deleteById() → DELETE FROM skills WHERE id = ?
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    /**
     * Derived query: SELECT * FROM skills WHERE UPPER(name) = UPPER(?)
     * Used to find an existing skill so "java" and "Java" are the same row.
     */
    Optional<Skill> findByNameIgnoreCase(String name);
}
