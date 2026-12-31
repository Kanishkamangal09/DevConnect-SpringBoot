package com.devconnect.dto.developer;

import com.devconnect.model.Developer;
import com.devconnect.model.MemberStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO for Developer data returned by DevConnect APIs.
 *
 * This class defines the stable public API contract for a Developer resource.
 * It deliberately excludes internal fields (version, passwordHash, etc.) and
 * flattens relationships for client convenience.
 *
 * The static factory method {@link #from(Developer)} is the single, canonical
 * way to produce a DeveloperResponse from a Developer entity. Centralizing the
 * mapping here means that if the entity or the response shape changes, there is
 * exactly one place to update.
 */
public class DeveloperResponse {

    private Long id;
    private String name;
    private String email;
    private String bio;
    private Integer yearsOfExperience;
    private String githubUsername;
    private String githubUrl;
    private String linkedinUrl;
    private List<String> skills;    // Flattened from Set<Skill> — client gets names only
    private int activeProjectCount; // Computed field — not a column in the developer table
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // -------------------------------------------------------------------------
    // Static Factory Method
    // -------------------------------------------------------------------------

    /**
     * Creates a {@link DeveloperResponse} from a {@link Developer} entity.
     *
     * This is a static factory method, not a mapper class. For the scale of
     * DevConnect, in-class mapping is clear and maintainable. If the project
     * grows to need more complex mapping, a dedicated mapper (MapStruct) is
     * the recommended next step.
     *
     * @param developer the Developer entity loaded from the repository; must not be null
     * @return a fully populated DeveloperResponse
     */
    public static DeveloperResponse from(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.id = developer.getId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.bio = developer.getBio();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUsername = developer.getGithubUsername();
        response.githubUrl = developer.getGithubUrl();
        response.linkedinUrl = developer.getLinkedinUrl();

        // Map the Set<Skill> to a List<String> of skill names
        // The null check guards against lazy-loading scenarios where skills
        // might not have been fetched from the database yet.
        if (developer.getSkills() != null) {
            response.skills = developer.getSkills()
                    .stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .collect(Collectors.toList());
        } else {
            response.skills = List.of();
        }

        // Compute the number of active project memberships.
        // ProjectMember has a status field; we count only ACTIVE memberships.
        if (developer.getProjectMembers() != null) {
            response.activeProjectCount = (int) developer.getProjectMembers()
                    .stream()
                    .filter(pm -> pm.getStatus() == MemberStatus.ACTIVE)   // status is an enum
                    .count();
        } else {
            response.activeProjectCount = 0;
        }

        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();

        return response;
    }

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public DeveloperResponse() {
    }

    // -------------------------------------------------------------------------
    // Getters (no setters — this is a read-only response object)
    // -------------------------------------------------------------------------

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getBio() {
        return bio;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public int getActiveProjectCount() {
        return activeProjectCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}