package com.devconnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "developers",
       uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 1000)
    private String bio;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "github_username", length = 39)   // GitHub's maximum username length
    private String githubUsername;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    // ─── Many-to-Many with Skill ──────────────────────────────────
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "developer_skills",
        joinColumns = @JoinColumn(name = "developer_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> skills = new ArrayList<>();

    // (skillIds for TICKET-015 now arrive in CreateDeveloperRequest, not on the entity)

    // ─── One-to-Many with Project (owned projects) ────────────────
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL)
    @JsonIgnore  // Prevent infinite recursion: Developer→Project→Developer→...
    private List<Project> ownedProjects = new ArrayList<>();

    // ─── One-to-Many with ProjectMember (projects this developer belongs to) ──
    // Used by DeveloperResponse.activeProjectCount.
    // A Set (not a List) so it can be JOIN FETCHed together with "skills":
    // Hibernate cannot fetch two Lists ("bags") in one query.
    // cascade REMOVE: deleting a developer also deletes their memberships.
    @OneToMany(mappedBy = "developer", cascade = CascadeType.REMOVE)
    @JsonIgnore
    private Set<ProjectMember> projectMembers = new HashSet<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Developer() {}

    // Getters and setters for all fields...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public String getGithubUsername() { return githubUsername; }
    public void setGithubUsername(String githubUsername) { this.githubUsername = githubUsername; }
    public Integer getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(Integer yearsOfExperience) { this.yearsOfExperience = yearsOfExperience; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public List<Skill> getSkills() { return skills; }
    public void setSkills(List<Skill> skills) { this.skills = skills; }
    public List<Project> getOwnedProjects() { return ownedProjects; }
    public Set<ProjectMember> getProjectMembers() { return projectMembers; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}