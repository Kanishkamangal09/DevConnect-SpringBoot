package com.devconnect.DevConnect.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A developer profile.
 *
 * <p>Email and phone number are unique across all developers; the service layer enforces this
 * before saving so the API can answer with 409 CONFLICT instead of a database error.</p>
 */
@Entity
@Table(
        name = "developers",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_developers_email", columnNames = "email"),
                @UniqueConstraint(name = "uk_developers_phone_number", columnNames = "phone_number")
        })
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(length = 1000)
    private String bio;

    private String city;

    /**
     * Skills are stored in their own table rather than as a delimited string, so that skill search
     * can be expressed as a real join.
     */
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "developer_skills",
            joinColumns = @JoinColumn(name = "developer_id", foreignKey = @ForeignKey(name = "fk_developer_skills_developer")))
    @Column(name = "skill", nullable = false)
    private List<String> skills = new ArrayList<>();

    @Column(name = "linkedin_url")
    private String linkedInURL;

    @Column(name = "github_url")
    private String githubURL;

    @Column(name = "years_of_experience")
    private Double yearsOfExperience;

    /** Server-controlled: set once on insert and never updated. */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Inverse side of the relationship; {@link Project#developer} owns the foreign key.
     *
     * <p>{@code orphanRemoval} is deliberately off. With it on, moving a project to another
     * developer — which removes it from this list before it joins the other — would be read as
     * orphaning and would delete the row. Cascading REMOVE still cleans up a developer's projects
     * if the developer itself is deleted.</p>
     */
    @OneToMany(mappedBy = "developer", cascade = CascadeType.ALL)
    private List<Project> projects = new ArrayList<>();

    public Developer() {
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // ─── Getters and setters ──────────────────────────────────────────────

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getSkills() {
        return skills;
    }

    /**
     * Replaces the skill list in place. The existing collection instance is kept because Hibernate
     * tracks it; assigning a brand new list to a managed entity would detach the one it owns.
     */
    public void setSkills(List<String> skills) {
        this.skills.clear();
        if (skills != null) {
            this.skills.addAll(skills);
        }
    }

    public String getLinkedInURL() {
        return linkedInURL;
    }

    public void setLinkedInURL(String linkedInURL) {
        this.linkedInURL = linkedInURL;
    }

    public String getGithubURL() {
        return githubURL;
    }

    public void setGithubURL(String githubURL) {
        this.githubURL = githubURL;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Project> getProjects() {
        return projects;
    }

    // ─── Relationship helpers ─────────────────────────────────────────────
    // Both sides of a bidirectional association have to be kept in step by hand. Setting only the
    // owning side updates the database but leaves this list stale for the rest of the persistence
    // context, so a developer read back in the same transaction would appear to have no projects.

    /** Attaches a project to this developer, setting both sides of the relationship. */
    public void addProject(Project project) {
        if (project == null || projects.contains(project)) {
            return;
        }
        projects.add(project);
        project.setDeveloper(this);
    }

    /**
     * Detaches a project from this developer's list without clearing the project's own reference —
     * the caller is expected to hand it straight to another developer via {@link #addProject}.
     */
    public void removeProject(Project project) {
        projects.remove(project);
    }
}
