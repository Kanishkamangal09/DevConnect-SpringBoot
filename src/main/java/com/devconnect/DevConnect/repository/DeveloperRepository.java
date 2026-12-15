package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Persistence for {@link Developer}. Standard CRUD and id lookups come from {@link JpaRepository};
 * everything below is either a derived query or JPQL over entity and property names.
 */
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Derived existence checks, used to answer 409 CONFLICT before saving ──

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    /** Same check, ignoring one record — so updating a developer does not collide with itself. */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    Optional<Developer> findByEmailIgnoreCase(String email);

    // ─── Skill search ─────────────────────────────────────────────────────

    /**
     * Developers having the given skill, matched without regard to case.
     *
     * <p>A derived method cannot express a join into an element collection, so this is JPQL with a
     * bound parameter. {@code DISTINCT} keeps a developer from appearing more than once when the
     * join matches several rows.</p>
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Developer> searchBySkill(@Param("skill") String skill);

    // ─── List support ─────────────────────────────────────────────────────

    /**
     * All developers with their skills already loaded, so building a list response does not fire
     * one extra query per developer.
     */
    @Query("SELECT DISTINCT d FROM Developer d LEFT JOIN FETCH d.skills")
    List<Developer> findAllWithSkills();
}
