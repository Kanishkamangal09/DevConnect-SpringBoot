package com.devconnect.service.impl;

import com.devconnect.dto.ProjectMemberResponse;
import com.devconnect.dto.project.CreateProjectRequest;
import com.devconnect.dto.project.ProjectApplicationRequest;
import com.devconnect.dto.project.ProjectResponse;
import com.devconnect.model.Developer;
import com.devconnect.model.MemberRole;
import com.devconnect.model.MemberStatus;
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
 * Works with DTOs: CreateProjectRequest in, ProjectResponse out.
 *
 * Relationships:
 *   - owner     → Many-to-One with Developer (looked up from ownerDeveloperId)
 *   - techStack → Many-to-Many with Skill    (requiredSkillIds + skill names)
 *   - members   → One-to-Many with ProjectMember (the owner is added as OWNER on create)
 *
 * @Transactional(readOnly = true) on the class: every method runs in a read-only
 * transaction by default; methods that write override it with @Transactional.
 */
@Service
@Transactional(readOnly = true)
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

    // -------------------------------------------------------------------------
    // Create
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = developerRepository.findById(request.getOwnerDeveloperId())
                .orElseThrow(() -> new RuntimeException(
                    "Developer not found with id: " + request.getOwnerDeveloperId()
                ));

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setMaxTeamSize(request.getMaxTeamSize());
        project.setDeadline(request.getDeadline());
        project.setRepositoryUrl(request.getRepositoryUrl());
        project.setStatus(request.getStatus() != null ? request.getStatus() : ProjectStatus.OPEN);

        // Required skills (DC-62): catalog skills by ID, plus optional names
        project.setTechStack(resolveTechStack(request.getRequiredSkillIds(), request.getTechStack()));

        // Automatically add the owner as an ACTIVE OWNER member.
        // cascade = ALL on Project.members means saving the project saves this row too.
        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setProject(project);
        ownerMembership.setDeveloper(owner);
        ownerMembership.setRole(MemberRole.OWNER);
        ownerMembership.setStatus(MemberStatus.ACTIVE);
        project.getMembers().add(ownerMembership);

        // save() generates: INSERT INTO projects (...),
        // one INSERT INTO project_tech_stack (project_id, skill_id) per skill,
        // and INSERT INTO project_members (...) for the owner.
        // @PrePersist sets createdAt/updatedAt.
        Project saved = projectRepository.save(project);
        return ProjectResponse.from(saved);
    }

    // -------------------------------------------------------------------------
    // Read
    // -------------------------------------------------------------------------

    @Override
    public List<ProjectResponse> getAllProjects() {
        return toResponses(projectRepository.findAll());
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectResponse::from);
    }

    @Override
    public List<ProjectResponse> getProjectsByStatus(ProjectStatus status) {
        // Loads projects AND their tech stacks in one query (avoids N+1 for tech stacks)
        return toResponses(projectRepository.findByStatusWithTechStack(status));
    }

    @Override
    public List<ProjectResponse> getProjectsByOwner(Long ownerId) {
        return toResponses(projectRepository.findByOwnerId(ownerId));
    }

    @Override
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

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new RuntimeException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
        // Hibernate removes the project's rows in project_tech_stack and project_members
        // (cascade = ALL on members), then DELETE FROM projects WHERE id = ?
    }

    // -------------------------------------------------------------------------
    // Apply (DC-63) — stub
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void applyToProject(Long projectId, ProjectApplicationRequest request) {
        // The request has already been validated (@Valid) by the time we get here.
        // Business logic (create a PENDING ProjectMember, check team size, etc.)
        // will be added in a later lecture.
        throw new UnsupportedOperationException(
            "Applying to a project is not implemented yet (coming in a later lecture)"
        );
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /** Converts entities to response DTOs (inside the current transaction). */
    private List<ProjectResponse> toResponses(List<Project> projects) {
        return projects.stream()
                .map(ProjectResponse::from)
                .toList();
    }

    /**
     * Builds the project's tech stack from:
     *   - requiredSkillIds: EXISTING catalog skills (unknown IDs → IllegalArgumentException)
     *   - names:            optional skill names, found or created in the catalog
     * Duplicates (same skill given twice) are kept only once.
     */
    private List<Skill> resolveTechStack(List<Long> requiredSkillIds, List<String> names) {
        List<Skill> result = new ArrayList<>(skillService.findSkillsByIds(requiredSkillIds));

        if (names != null) {
            for (String name : names) {
                Skill skill = skillService.findOrCreateSkill(name);
                boolean alreadyAdded = result.stream()
                    .anyMatch(s -> s.getId().equals(skill.getId()));
                if (!alreadyAdded) {
                    result.add(skill);
                }
            }
        }

        // Remove duplicate IDs inside requiredSkillIds itself, e.g. [1, 1]
        List<Skill> unique = new ArrayList<>();
        for (Skill s : result) {
            if (unique.stream().noneMatch(u -> u.getId().equals(s.getId()))) {
                unique.add(s);
            }
        }
        return unique;
    }
}
