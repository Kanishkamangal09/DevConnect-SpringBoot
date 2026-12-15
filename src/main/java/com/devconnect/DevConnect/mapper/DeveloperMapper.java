package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperUpdateRequest;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between {@link Developer} entities and the developer DTO contracts.
 *
 * <p>Used by the service layer only. Controllers never see entities and repositories never see
 * DTOs.</p>
 *
 * <p>Every method that touches a lazy association must be called inside the service's transaction;
 * {@code spring.jpa.open-in-view} is off, so the session is closed by the time the response is
 * serialised.</p>
 */
@Component
public class DeveloperMapper {

    private final ProjectMapper projectMapper;

    public DeveloperMapper(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    /** Builds a new entity from a create request. Id and createdAt stay server-controlled. */
    public Developer toEntity(DeveloperCreateRequest request) {
        Developer developer = new Developer();
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setSkills(request.skills());
        developer.setLinkedInURL(request.linkedInURL());
        developer.setGithubURL(request.githubURL());
        developer.setYearsOfExperience(request.yearsOfExperience());
        return developer;
    }

    /**
     * Full replacement (PUT): every client-settable field is overwritten, including with null.
     * The id, createdAt and the project list are left untouched.
     */
    public void applyFullUpdate(Developer developer, DeveloperUpdateRequest request) {
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setSkills(request.skills());
        developer.setLinkedInURL(request.linkedInURL());
        developer.setGithubURL(request.githubURL());
        developer.setYearsOfExperience(request.yearsOfExperience());
    }

    /**
     * Partial update (PATCH): a null field is left alone, which is what makes omitted fields keep
     * their current value. See {@link DeveloperPatchRequest} for how explicit nulls are handled.
     */
    public void applyPatch(Developer developer, DeveloperPatchRequest request) {
        if (request.name() != null) {
            developer.setName(request.name());
        }
        if (request.email() != null) {
            developer.setEmail(request.email());
        }
        if (request.phoneNumber() != null) {
            developer.setPhoneNumber(request.phoneNumber());
        }
        if (request.bio() != null) {
            developer.setBio(request.bio());
        }
        if (request.city() != null) {
            developer.setCity(request.city());
        }
        if (request.skills() != null) {
            developer.setSkills(request.skills());
        }
        if (request.linkedInURL() != null) {
            developer.setLinkedInURL(request.linkedInURL());
        }
        if (request.githubURL() != null) {
            developer.setGithubURL(request.githubURL());
        }
        if (request.yearsOfExperience() != null) {
            developer.setYearsOfExperience(request.yearsOfExperience());
        }
    }

    /** Full view, including the developer's projects as bounded summaries. */
    public DeveloperResponse toResponse(Developer developer) {
        List<ProjectSummaryResponse> projects = new ArrayList<>();
        if (developer.getProjects() != null) {
            developer.getProjects().forEach(project -> projects.add(projectMapper.toSummary(project)));
        }
        return new DeveloperResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getPhoneNumber(),
                developer.getBio(),
                developer.getCity(),
                List.copyOf(developer.getSkills()),
                developer.getLinkedInURL(),
                developer.getGithubURL(),
                developer.getYearsOfExperience(),
                developer.getCreatedAt(),
                projects);
    }

    /** Compact view for list responses and for the owner shown on a project. */
    public DeveloperSummaryResponse toSummary(Developer developer) {
        return new DeveloperSummaryResponse(
                developer.getId(),
                developer.getName(),
                developer.getEmail(),
                developer.getCity(),
                List.copyOf(developer.getSkills()),
                developer.getYearsOfExperience());
    }

    public List<DeveloperSummaryResponse> toSummaryList(List<Developer> developers) {
        List<DeveloperSummaryResponse> summaries = new ArrayList<>(developers.size());
        developers.forEach(developer -> summaries.add(toSummary(developer)));
        return summaries;
    }
}
