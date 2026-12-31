package com.devconnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.devconnect.validation.NoHtmlContent;

import java.util.List;

/**
 * Request DTO for updating an existing Developer profile on DevConnect.
 *
 * All fields are optional. A null value for any field means "do not update
 * this field". The service layer is responsible for applying only the
 * non-null fields to the entity.
 *
 * Validation annotations still apply: if a client sends a non-null value
 * for a field, that value must still satisfy all constraints.
 */
public class UpdateDeveloperRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    // Same rules as CreateDeveloperRequest — otherwise HTML could sneak in via an update
    @Size(max = 1000, message = "Bio must not exceed 1000 characters")
    @NoHtmlContent(message = "Bio must not contain HTML (the characters < and > are not allowed)")
    private String bio;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Integer yearsOfExperience;

    @Pattern(
        regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$",
        message = "GitHub username must be 1–39 characters and may only contain " +
                  "alphanumeric characters or single hyphens, and cannot begin or end with a hyphen"
    )
    private String githubUsername;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedinUrl;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

    /**
     * Optional. If provided, REPLACES the developer's whole skill list
     * (names; unknown ones are added to the catalog). Omit it to keep the current skills.
     */
    private List<@NotBlank(message = "Skill names must not be blank") String> skills;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public UpdateDeveloperRequest() {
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
}