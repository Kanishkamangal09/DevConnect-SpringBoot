package com.devconnect.dto.project;

import com.devconnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.model.MemberStatus;
import com.devconnect.model.Project;
import com.devconnect.model.ProjectMember;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Response DTO for Project data returned by DevConnect APIs.
 *
 * Includes a summary of team members as nested {@link MemberSummary} objects,
 * which gives the frontend enough information to render a project card without
 * needing to call a separate /api/v1/developers endpoint for each member.
 *
 * Developers are always nested as {@link DeveloperSummaryResponse} objects (DC-65):
 *   "ownerSummary": { "id": 1, "name": "Riya" }
 *   "members": [ { "developer": { "id": 1, "name": "Riya" }, "role": "OWNER", ... } ]
 */
public class ProjectResponse {

    private Long id;
    private String title;
    private String description;
    private DeveloperSummaryResponse ownerSummary;   // DC-65: replaces ownerDeveloperId + ownerName
    private Integer maxTeamSize;
    private int currentMemberCount;
    private LocalDate deadline;
    private String repositoryUrl;
    private String status;      // OPEN, IN_PROGRESS, COMPLETED, CANCELLED
    private List<String> techStack;   // required skill names, sorted A→Z
    private List<MemberSummary> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // -------------------------------------------------------------------------
    // Nested DTO for member summaries
    // -------------------------------------------------------------------------

    /**
     * A lightweight summary of a project member.
     *
     * This is a static nested class (not a separate file) because it only makes
     * sense in the context of a ProjectResponse. If it were reused elsewhere,
     * it would be promoted to a top-level class.
     */
    public static class MemberSummary {
        private DeveloperSummaryResponse developer;   // DC-65: replaces developerId + developerName
        private String role;         // OWNER, CONTRIBUTOR
        private String status;       // ACTIVE, INVITED, PENDING, LEFT

        public MemberSummary() {
        }

        public static MemberSummary from(ProjectMember pm) {
            MemberSummary summary = new MemberSummary();
            summary.developer = DeveloperSummaryResponse.from(pm.getDeveloper());
            // role and status are enums in the entity; the API exposes their names as text
            summary.role = pm.getRole() != null ? pm.getRole().name() : null;
            summary.status = pm.getStatus() != null ? pm.getStatus().name() : null;
            return summary;
        }

        public DeveloperSummaryResponse getDeveloper() { return developer; }
        public String getRole() { return role; }
        public String getStatus() { return status; }
    }

    // -------------------------------------------------------------------------
    // Static Factory Method
    // -------------------------------------------------------------------------

    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.id = project.getId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.ownerSummary = DeveloperSummaryResponse.from(project.getOwner());
        response.maxTeamSize = project.getMaxTeamSize();
        response.deadline = project.getDeadline();
        response.repositoryUrl = project.getRepositoryUrl();
        response.status = project.getStatus() != null ? project.getStatus().name() : null;

        response.techStack = project.getTechStack() != null
                ? project.getTechStack().stream()
                        .map(skill -> skill.getName())
                        .sorted()
                        .collect(Collectors.toList())
                : List.of();

        if (project.getMembers() != null) {
            response.members = project.getMembers()
                    .stream()
                    .map(MemberSummary::from)
                    .collect(Collectors.toList());

            // Count only members with ACTIVE status for currentMemberCount
            response.currentMemberCount = (int) project.getMembers()
                    .stream()
                    .filter(pm -> pm.getStatus() == MemberStatus.ACTIVE)
                    .count();
        } else {
            response.members = List.of();
            response.currentMemberCount = 0;
        }

        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();

        return response;
    }

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public ProjectResponse() {
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public DeveloperSummaryResponse getOwnerSummary() { return ownerSummary; }
    public Integer getMaxTeamSize() { return maxTeamSize; }
    public int getCurrentMemberCount() { return currentMemberCount; }
    public LocalDate getDeadline() { return deadline; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getStatus() { return status; }
    public List<String> getTechStack() { return techStack; }
    public List<MemberSummary> getMembers() { return members; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
