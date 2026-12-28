package com.devconnect.repository;

import com.devconnect.model.Developer;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ProjectMemberRepository provides database operations for ProjectMember entities
 * (which developer has joined which project, and with what role).
 */
@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    /** Derived query: SELECT * FROM project_members WHERE project_id = ? */
    List<ProjectMember> findByProject(Project project);

    /** Derived query: has this developer already joined this project? */
    boolean existsByProjectAndDeveloper(Project project, Developer developer);

    /** Derived query: SELECT COUNT(*) FROM project_members WHERE project_id = ? */
    long countByProject(Project project);
}
