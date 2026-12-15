package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectUpdateRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between {@link Project} entities and the project DTO contracts.
 *
 * <p>These methods move scalar fields only. The owning developer is never touched here: a request
 * carries a {@code developerId}, and the service resolves it through the repository and wires both
 * sides of the relationship itself. Mappers do no persistence work and no relationship work.</p>
 */
@Component
public class ProjectMapper {

    /** Builds a new entity from a create request. The service attaches the owner afterwards. */
    public Project toEntity(ProjectCreateRequest request) {
        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setTechStack(request.techStack());
        project.setRepositoryURL(request.repositoryURL());
        project.setStatus(request.status());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
        return project;
    }

    /**
     * Full replacement (PUT): every client-settable field is overwritten, including with null.
     * Id, createdAt and the owning developer are left untouched.
     */
    public void applyFullUpdate(Project project, ProjectUpdateRequest request) {
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setTechStack(request.techStack());
        project.setRepositoryURL(request.repositoryURL());
        project.setStatus(request.status());
        project.setStartDate(request.startDate());
        project.setEndDate(request.endDate());
    }

    /**
     * Partial update (PATCH): null fields are left alone.
     */
    public void applyPatch(Project project, ProjectPatchRequest request) {
        if (request.title() != null) {
            project.setTitle(request.title());
        }
        if (request.description() != null) {
            project.setDescription(request.description());
        }
        if (request.techStack() != null) {
            project.setTechStack(request.techStack());
        }
        if (request.repositoryURL() != null) {
            project.setRepositoryURL(request.repositoryURL());
        }
        if (request.status() != null) {
            project.setStatus(request.status());
        }
        if (request.startDate() != null) {
            project.setStartDate(request.startDate());
        }
        if (request.endDate() != null) {
            project.setEndDate(request.endDate());
        }
    }

    /** Full view, with the owner as a bounded summary that carries no projects of its own. */
    public ProjectResponse toResponse(Project project) {
        Developer developer = project.getDeveloper();
        DeveloperSummaryResponse owner = new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getCity(),
                List.copyOf(developer.getSkills()),
                developer.getYearsOfExperience());
        return new ProjectResponse(
                project.getId(),
                project.getTitle(),
                project.getDescription(),
                List.copyOf(project.getTechStack()),
                project.getRepositoryURL(),
                project.getStatus(),
                project.getStartDate(),
                project.getEndDate(),
                project.getCreatedAt(),
                owner);
    }

    /** Compact view for list responses; the owner appears as an id only. */
    public ProjectSummaryResponse toSummary(Project project) {
        return new ProjectSummaryResponse(
                project.getId(),
                project.getTitle(),
                project.getStatus(),
                List.copyOf(project.getTechStack()),
                project.getDeveloper() != null ? project.getDeveloper().getId() : null);
    }

    public List<ProjectSummaryResponse> toSummaryList(List<Project> projects) {
        List<ProjectSummaryResponse> summaries = new ArrayList<>(projects.size());
        projects.forEach(project -> summaries.add(toSummary(project)));
        return summaries;
    }
}
