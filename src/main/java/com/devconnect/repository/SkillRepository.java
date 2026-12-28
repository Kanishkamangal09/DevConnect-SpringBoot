package com.devconnect.repository;

import com.devconnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * SkillRepository provides all database operations for Skill entities.
 *
 * Everything the skill catalog needs is inherited from JpaRepository:
 *   save()       → INSERT INTO skills ...
 *   findAll()    → SELECT * FROM skills
 *   existsById() → SELECT COUNT(*) FROM skills WHERE id = ?
 *   deleteById() → DELETE FROM skills WHERE id = ?
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
}
