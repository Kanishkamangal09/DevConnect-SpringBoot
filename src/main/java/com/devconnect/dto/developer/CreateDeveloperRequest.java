package com.devconnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import com.devconnect.validation.NoHtmlContent;

import java.util.List;

/**
 * Request DTO for creating a new Developer profile on DevConnect.
 *
 * This object is the authoritative contract for what data a client must supply
 * when calling POST /api/v1/developers. It carries Bean Validation annotations so
 * that invalid data is rejected by Spring before it reaches the service layer.
 *
 * Do NOT add JPA annotations here. This is a plain Java object.
 */
public class CreateDeveloperRequest {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    // max 1000 matches the developers.bio column (VARCHAR(1000)) — a longer value
    // would pass validation and then fail in the database with a 500.
    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    @NoHtmlContent(message = "Bio must not contain HTML (the characters < and > are not allowed)")
    private String bio;  // Optional field — no @NotBlank

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Integer yearsOfExperience;

    /**
     * GitHub username must start with a letter or digit and may contain hyphens,
     * but cannot start or end with a hyphen. Maximum 39 characters per GitHub rules.
     * This field is optional.
     */
    @Pattern(
        regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
        message = "GitHub username must be 1–39 characters and may only contain " +
                  "alphanumeric characters or single hyphens, and cannot begin or end with a hyphen"
    )
    private String githubUsername;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedinUrl;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;  // Optional — kept from the original profile fields

    /**
     * Optional skill NAMES, e.g. ["Java", "Spring Boot"].
     * Unknown names are added to the skill catalog automatically.
     */
    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    /**
     * Optional IDs of EXISTING catalog skills, e.g. [1, 3] (TICKET-015).
     * Names and IDs can be combined; the total is limited to 10 skills (TICKET-008).
     */
    private List<@NotNull @Positive(message = "Skill IDs must be positive numbers") Long> skillIds;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public CreateDeveloperRequest() {
        // Default constructor required by Jackson for JSON deserialization
    }

    public CreateDeveloperRequest(
            String name,
            String email,
            String bio,
            Integer yearsOfExperience,
            String githubUsername,
            String linkedinUrl) {
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.yearsOfExperience = yearsOfExperience;
        this.githubUsername = githubUsername;
        this.linkedinUrl = linkedinUrl;
    }

    // -------------------------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------------------------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Integer getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Integer yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUsername() {
        return githubUsername;
    }

    public void setGithubUsername(String githubUsername) {
        this.githubUsername = githubUsername;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }
}