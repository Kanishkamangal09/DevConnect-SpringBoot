package com.devconnect.service.impl;

import com.devconnect.dto.ProjectMemberResponse;
import com.devconnect.model.Developer;
import com.devconnect.model.MemberRole;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectMember;
import com.devconnect.model.ProjectStatus;
import com.devconnect.model.Skill;
import com.devconnect.repository.DeveloperRepository;
import com.devconnect.repository.ProjectMemberRepository;
import com.devconnect.repository.ProjectRepository;
import com.devconnect.service.ProjectService;
import com.devconnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ProjectServiceImpl stores projects in PostgreSQL via ProjectRepository (TICKET-012).
 *
 * Relationships:
 *   - owner     → Many-to-One with Developer (looked up from the request's "ownerId")
 *   - techStack → Many-to-Many with Skill    (names turned into Skill rows)
 *   - members   → One-to-Many with ProjectMember (the owner is added as OWNER on create)
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final SkillService skillService;

    // Constructor injection — Spring provides all four beans
    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMemberRepository projectMemberRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.skillService = skillService;
    }

    @Override
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
        // Hibernate generates: SELECT * FROM projects
    }

    @Override
    public Optional<Project> getProjectById(Long id) {
        return projectRepository.findById(id);
        // Hibernate generates: SELECT * FROM projects WHERE id = ?
    }

    @Override
    @Transactional
    public Project createProject(Project project) {
        if (project.getTitle() == null || project.getTitle().isBlank()) {
            throw new RuntimeException("Project title is required");
        }

        // Every project needs an owner (owner_id is NOT NULL)
        Long ownerId = project.getOwnerId();
        if (ownerId == null) {
            throw new RuntimeException("ownerId is required");
        }
        Developer owner = developerRepository.findById(ownerId)
            .orElseThrow(() -> new RuntimeException("Developer not found: " + ownerId));
        project.setOwner(owner);

        // Swap the tech-stack names from the request for real Skill rows
        project.setTechStack(resolveSkills(project.getTechStack()));

        // Ignore any "id" sent in the request — the database assigns it
        project.setId(null);

        // The owner is automatically the project's first member, with role OWNER.
        // cascade = ALL on Project.members means saving the project saves this row too.
        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setProject(project);
        ownerMembership.setDeveloper(owner);
        ownerMembership.setRole(MemberRole.OWNER);
        project.getMembers().add(ownerMembership);

        // save() generates: INSERT INTO projects (...) VALUES (...),
        // one INSERT INTO project_tech_stack (project_id, skill_id) per skill,
        // and INSERT INTO project_members (...) for the owner.
        // @PrePersist sets createdAt/updatedAt and defaults status to OPEN.
        return projectRepository.save(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new RuntimeException("Project not found: " + id);
        }
        projectRepository.deleteById(id);
        // Hibernate removes the project's rows in project_tech_stack and project_members
        // (cascade = ALL on members), then DELETE FROM projects WHERE id = ?
    }

    @Override
    public List<Project> getProjectsByStatus(ProjectStatus status) {
        // Loads projects AND their tech stacks in one query (avoids N+1)
        return projectRepository.findByStatusWithTechStack(status);
    }

    @Override
    public List<Project> getProjectsByOwner(Long ownerId) {
        return projectRepository.findByOwnerId(ownerId);
    }

    @Override
    @Transactional(readOnly = true)   // keeps the session open while we read each member's developer
    public Optional<List<ProjectMemberResponse>> getProjectMembers(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            return Optional.empty();
        }

        // findByProject generates: SELECT * FROM project_members WHERE project_id = ?
        List<ProjectMemberResponse> members = projectMemberRepository.findByProject(project.get())
            .stream()
            .map(ProjectMemberResponse::from)
            .toList();

        return Optional.of(members);
    }

    /**
     * Turns the tech stack from a JSON request (skills that only carry a name)
     * into real Skill rows, skipping duplicates like "Java" / "java".
     */
    private List<Skill> resolveSkills(List<Skill> requested) {
        List<Skill> result = new ArrayList<>();
        if (requested == null) {
            return result;
        }
        for (Skill s : requested) {
            if (s == null || s.getName() == null || s.getName().isBlank()) {
                throw new RuntimeException("Every tech stack skill needs a name");
            }
            boolean alreadyAdded = result.stream()
                .anyMatch(r -> r.getName().equalsIgnoreCase(s.getName().trim()));
            if (!alreadyAdded) {
                result.add(skillService.findOrCreateSkill(s.getName()));
            }
        }
        return result;
    }
}
