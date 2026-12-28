package com.devconnect.repository;

import com.devconnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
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
     * Spring parses: findBy → WHERE, Status → status column
     */
    List<Project> findByStatus(String status);

    /**
     * Derived query: SELECT * FROM projects WHERE owner_id = ?
     * Spring parses: findBy → WHERE, OwnerId → ownerId field (owner_id column)
     */
    List<Project> findByOwnerId(Long ownerId);
}
