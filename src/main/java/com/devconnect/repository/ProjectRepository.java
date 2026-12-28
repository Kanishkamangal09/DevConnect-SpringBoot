package com.devconnect.repository;

import com.devconnect.model.Developer;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ProjectRepository provides all database operations for Project entities (TICKET-011).
 *
 * Inherited from JpaRepository: save, findById, findAll, existsById, deleteById, count...
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Derived query: SELECT * FROM projects WHERE owner_id = ?
     * Takes the Developer entity; Spring compares by its id.
     */
    List<Project> findByOwner(Developer owner);

    /**
     * SELECT * FROM projects WHERE owner_id = ?   (TICKET-011, used by ?ownerId=)
     *
     * Same result as findByOwner, but takes just the ID — no need to load the Developer first.
     * Written as explicit JPQL because Project has a JSON-only "ownerId" getter; without
     * @Query, Spring would try to query that (non-database) property.
     */
    @Query("SELECT p FROM Project p WHERE p.owner.id = :ownerId")
    List<Project> findByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * Derived query: SELECT * FROM projects WHERE status = ?
     */
    List<Project> findByStatus(ProjectStatus status);

    /**
     * Derived query: SELECT COUNT(*) FROM projects WHERE status = ?
     */
    long countByStatus(ProjectStatus status);

    /**
     * Same as findByStatus, but loads each project's tech stack in the SAME query
     * (LEFT JOIN FETCH) — avoids N+1. Used by GET /api/v1/projects?status=
     */
    @Query("SELECT p FROM Project p LEFT JOIN FETCH p.techStack WHERE p.status = :status")
    List<Project> findByStatusWithTechStack(@Param("status") ProjectStatus status);

    /**
     * Derived query: is any project using this skill in its tech stack?
     * Used to block deleting a skill that a project still needs.
     */
    boolean existsByTechStack_Id(Long skillId);
}
