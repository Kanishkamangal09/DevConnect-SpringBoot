package com.devconnect.repository;

import com.devconnect.model.Developer;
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
     * IgnoreCase → LOWER(email) = LOWER(?)
     */
    Optional<Developer> findByEmailIgnoreCase(String email);

    /**
     * Derived query: SELECT * FROM developers WHERE LOWER(name) LIKE LOWER('%?%')
     */
    List<Developer> findByNameContainingIgnoreCase(String name);

    /**
     * Derived query: SELECT * FROM developers WHERE email = ? AND name = ?
     */
    Optional<Developer> findByEmailAndName(String email, String name);

    /**
     * Custom JPQL query for skill-based search.
     * JPQL (Java Persistence Query Language) uses entity class names and field names,
     * not table/column names.
     *
     * This query:
     *   - Selects distinct Developer objects
     *   - Joins on the skills collection
     *   - Filters where skill name matches (case insensitive)
     *
     * "s" is now a Skill entity (not a String), so we compare its "name" field.
     */
    @Query("SELECT DISTINCT d FROM Developer d " +
           "JOIN d.skills s " +
           "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findBySkillName(@Param("skillName") String skillName);

    /**
     * Native SQL query (using actual table/column names, not entity names).
     * Use when JPQL can't express what you need.
     */
    @Query(value = "SELECT * FROM developers WHERE created_at > NOW() - INTERVAL '7 days'",
           nativeQuery = true)
    List<Developer> findRecentlyJoined();

    // More derived query examples (not all implemented — for reference):
    // List<Developer> findTop5ByOrderByCreatedAtDesc();          → newest 5
    // long countByName(String name);                             → count by name
    // boolean existsByEmail(String email);                       → exists check
    // List<Developer> findByCreatedAtAfter(LocalDateTime date);  → after a date
}