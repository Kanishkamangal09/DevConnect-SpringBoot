package com.devconnect.dto.project;

import com.devconnect.model.ProjectStatus;
import com.devconnect.validation.NoHtmlContent;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Request DTO for creating a new collaboration project on DevConnect.
 *
 * Called by POST /api/v1/projects.
 */
public class CreateProjectRequest {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 3, max = 200, message = "Project title must be between 3 and 200 characters")
    private String title;

    // max 2000 matches the projects.description column (TICKET-010: "max 2000 chars").
    @NotBlank(message = "Project description is required and must not be blank")
    @Size(min = 20, max = 2000, message = "Description must be between 20 and 2000 characters")
    @NoHtmlContent(message = "Description must not contain HTML (the characters < and > are not allowed)")
    private String description;

    /**
     * The developer who owns the project.
     * @JsonAlias also accepts the older field name "ownerId", so existing clients keep working.
     */
    @NotNull(message = "Owner developer ID is required")
    @Positive(message = "Owner developer ID must be a positive number")
    @JsonAlias("ownerId")
    private Long ownerDeveloperId;

    /**
     * Maximum number of developers the project owner wants to collaborate with.
     * Optional — if not specified, the project has no stated team size limit.
     */
    @Positive(message = "Max team size must be a positive number")
    private Integer maxTeamSize;

    /**
     * Expected project deadline. Must be a future date if provided.
     */
    @Future(message = "Project deadline must be a future date")
    private LocalDate deadline;

    /**
     * Repository URL for the project. Optional.
     */
    @Size(max = 500, message = "Repository URL must not exceed 500 characters")
    private String repositoryUrl;

    /**
     * IDs of catalog skills the project requires (DC-62).
     *
     * The outer @NotNull means the list must be present (it may be empty: []).
     * The annotations INSIDE the generic type — List<@NotNull @Positive Long> — are
     * "container element constraints": they are checked on every element of the list.
     */
    @NotNull(message = "Required skill IDs must be provided (use [] for none)")
    private List<@NotNull(message = "Required skill IDs must not contain null")
                 @Positive(message = "Required skill IDs must be positive numbers") Long> requiredSkillIds;

    /**
     * Optional tech stack given as skill NAMES, e.g. ["Java", "PostgreSQL"].
     * Unknown names are added to the catalog. Combined with requiredSkillIds.
     */
    private List<@NotBlank(message = "Tech stack names must not be blank") String> techStack;

    /**
     * Optional starting status. Defaults to OPEN when omitted.
     */
    private ProjectStatus status;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public CreateProjectRequest() {
    }

    public CreateProjectRequest(
            String title,
            String description,
            Long ownerDeveloperId,
            Integer maxTeamSize,
            LocalDate deadline,
            String repositoryUrl) {
        this.title = title;
        this.description = description;
        this.ownerDeveloperId = ownerDeveloperId;
        this.maxTeamSize = maxTeamSize;
        this.deadline = deadline;
        this.repositoryUrl = repositoryUrl;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerDeveloperId() {
        return ownerDeveloperId;
    }

    public void setOwnerDeveloperId(Long ownerDeveloperId) {
        this.ownerDeveloperId = ownerDeveloperId;
    }

    public Integer getMaxTeamSize() {
        return maxTeamSize;
    }

    public void setMaxTeamSize(Integer maxTeamSize) {
        this.maxTeamSize = maxTeamSize;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public void setRepositoryUrl(String repositoryUrl) {
        this.repositoryUrl = repositoryUrl;
    }

    public List<Long> getRequiredSkillIds() {
        return requiredSkillIds;
    }

    public void setRequiredSkillIds(List<Long> requiredSkillIds) {
        this.requiredSkillIds = requiredSkillIds;
    }

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }
}
