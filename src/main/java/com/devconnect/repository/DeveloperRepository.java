package com.devconnect.repository;

import com.devconnect.model.Developer;
import com.devconnect.model.Skill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * DeveloperRepository provides all database operations for Developer entities.
 *
 * JpaRepository<Developer, Long> means:
 *   - Developer: the entity type this repository manages
 *   - Long: the type of the entity's @Id field
 *
 * Spring Data JPA auto-generates the implementation at startup.
 * We write ZERO SQL for standard CRUD operations.
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Methods Inherited from JpaRepository ────────────────────
    // These are automatically available — no implementation needed:
    //
    // Developer save(Developer developer)        → INSERT or UPDATE
    // Optional<Developer> findById(Long id)      → SELECT WHERE id = ?
    // List<Developer> findAll()                  → SELECT * FROM developers
    // Page<Developer> findAll(Pageable pageable) → paginated SELECT
    // void deleteById(Long id)                   → DELETE WHERE id = ?
    // boolean existsById(Long id)                → SELECT COUNT WHERE id = ?
    // long count()                               → SELECT COUNT(*)
    // void deleteAll()                           → DELETE all rows

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /**
     * Derived query: SELECT * FROM developers WHERE email = ?
     * Spring parses: findBy → WHERE, Email → email column
     */
    Optional<Developer> findByEmail(String email);

    /**
     * Derived query: SELECT * FROM developers WHERE email = ? (case insensitive)
     * IgnoreCase → UPPER(email) = UPPER(?)
     */
    Optional<Developer> findByEmailIgnoreCase(String email);

    /**
     * Derived query: SELECT * FROM developers WHERE UPPER(name) LIKE UPPER('%?%')
     */
    List<Developer> findByNameContainingIgnoreCase(String name);

    /**
     * Derived query: SELECT * FROM developers WHERE email = ? AND name = ?
     */
    Optional<Developer> findByEmailAndName(String email, String name);

    // ─── Loading skills efficiently (avoiding N+1) ────────────────

    /**
     * Fetch with skills (and project memberships) eagerly for this specific query.
     * @EntityGraph tells Hibernate to load them in the SAME query (a JOIN),
     * instead of extra SELECTs later. "WithSkills" in the name is just a label —
     * Spring ignores the words between "find" and "By".
     * projectMembers is needed by DeveloperResponse.activeProjectCount.
     */
    @EntityGraph(attributePaths = {"skills", "projectMembers"})
    Optional<Developer> findWithSkillsById(Long id);

    /**
     * JOIN FETCH to solve N+1 when loading all developers with skills:
     * ONE query instead of 1 (developers) + N (skills) + N (memberships).
     * Possible because projectMembers is a Set — Hibernate can't JOIN FETCH two Lists at once.
     */
    @Query("SELECT DISTINCT d FROM Developer d " +
           "LEFT JOIN FETCH d.skills " +
           "LEFT JOIN FETCH d.projectMembers")
    List<Developer> findAllWithSkills();

    /**
     * Same JOIN FETCH, but sorted — used by GET /developers?sort=name.
     * Spring adds "ORDER BY ..." from the Sort parameter.
     * No DISTINCT here: PostgreSQL rejects DISTINCT combined with ORDER BY LOWER(name),
     * and Hibernate already removes the duplicate developers that the JOIN produces.
     */
    @Query("SELECT d FROM Developer d " +
           "LEFT JOIN FETCH d.skills " +
           "LEFT JOIN FETCH d.projectMembers")
    List<Developer> findAllWithSkills(Sort sort);

    // ─── Skill-based search ───────────────────────────────────────

    /**
     * Custom JPQL query for skill-based search (used by GET /developers/search?skill=).
     * JPQL uses entity class names and field names, not table/column names.
     * "s" is a Skill entity, so we compare its "name" field.
     */
    @Query("SELECT DISTINCT d FROM Developer d " +
           "JOIN d.skills s " +
           "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findBySkillName(@Param("skillName") String skillName);

    /**
     * Paginated version for use in Lecture 8.
     * Same query, but returns one "page" of results (e.g. 10 at a time).
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)")
    Page<Developer> findBySkillName(@Param("skillName") String skillName, Pageable pageable);

    /**
     * Find developers who have a specific Skill entity (compares by the skill's id).
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE s = :skill")
    List<Developer> findBySkillsContaining(@Param("skill") Skill skill);

    // ─── Native SQL ───────────────────────────────────────────────

    /**
     * Native SQL query (using actual table/column names, not entity names).
     * Use when JPQL can't express what you need.
     */
    @Query(value = "SELECT * FROM developers WHERE created_at > NOW() - INTERVAL '7 days'",
           nativeQuery = true)
    List<Developer> findRecentlyJoined();
}
