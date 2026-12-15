package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Persistence for {@link Project}. Standard CRUD and id lookups come from {@link JpaRepository}.
 */
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Projects by developer, over the ManyToOne relationship ───────────

    /**
     * Projects belonging to one developer. Derived from the {@code developer} association and its
     * {@code id} property, so no JPQL is needed.
     */
    List<Project> findByDeveloperId(Long developerId);

    // ─── Duplicate checks: a title is unique within one developer ─────────

    boolean existsByDeveloperIdAndTitleIgnoreCase(Long developerId, String title);

    boolean existsByDeveloperIdAndTitleIgnoreCaseAndIdNot(Long developerId, String title, Long id);

    // ─── Tech-stack search ────────────────────────────────────────────────

    /**
     * Projects using the given technology, matched without regard to case. JPQL for the same
     * reason as {@link DeveloperRepository#searchBySkill(String)}: a join into an element
     * collection, de-duplicated with {@code DISTINCT}.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack t WHERE LOWER(t) = LOWER(:skill)")
    List<Project> searchByTechSkill(@Param("skill") String skill);

    // ─── List support ─────────────────────────────────────────────────────

    /** All projects with their tech stack already loaded, avoiding a query per project. */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN FETCH p.techStack")
    List<Project> findAllWithTechStack();
}
