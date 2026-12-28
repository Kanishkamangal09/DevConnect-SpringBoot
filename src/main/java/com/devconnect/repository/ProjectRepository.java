package com.devconnect.repository;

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
     * Derived query: SELECT * FROM projects WHERE status = ?
     * The parameter is the enum, because Project.status is now a ProjectStatus.
     */
    List<Project> findByStatus(ProjectStatus status);

    /**
     * SELECT * FROM projects WHERE owner_id = ?
     *
     * Written as an explicit JPQL query because Project has a JSON-only "ownerId"
     * getter; without @Query, Spring would try to query that (non-database) property
     * instead of following the "owner" relationship to its id.
     */
    @Query("SELECT p FROM Project p WHERE p.owner.id = :ownerId")
    List<Project> findByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * Derived query: is any project using this skill in its tech stack?
     * Spring parses: TechStack → the techStack collection, _Id → each Skill's id
     */
    boolean existsByTechStack_Id(Long skillId);
}
