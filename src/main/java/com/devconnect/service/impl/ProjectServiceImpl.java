package com.devconnect.service.impl;

import com.devconnect.model.Developer;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectStatus;
import com.devconnect.model.Skill;
import com.devconnect.repository.DeveloperRepository;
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
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    // Constructor injection — Spring provides all three beans
    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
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

        // save() generates: INSERT INTO projects (...) VALUES (...)
        // plus one INSERT INTO project_tech_stack (project_id, skill_id) per skill.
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
        return projectRepository.findByStatus(status);
    }

    @Override
    public List<Project> getProjectsByOwner(Long ownerId) {
        return projectRepository.findByOwnerId(ownerId);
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
