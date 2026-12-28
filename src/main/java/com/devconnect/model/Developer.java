package com.devconnect.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Developer is a JPA entity mapped to the "developers" table.
 * Hibernate will create/manage this table based on our annotations.
 */
@Entity                           // Required: marks this class as a JPA entity
@Table(name = "developers",       // Optional: specifies table name
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "email",
                             name = "uk_developers_email")
       })
public class Developer {

    @Id                                              // Marks this as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // DB auto-increments the ID
    private Long id;

    @Column(name = "name",
            nullable = false,    // NOT NULL constraint
            length = 100)        // VARCHAR(100)
    private String name;

    @Column(name = "email",
            nullable = false,
            unique = true,       // Unique constraint (alternative to @Table uniqueConstraints)
            length = 255)
    private String email;

    @Column(name = "bio",
            length = 1000)       // VARCHAR(1000), nullable by default
    private String bio;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    // ElementCollection stores List<String> in a separate table:
    // developer_skills (developer_id, skills)
    // We'll upgrade this to a proper Skill entity in Lecture 5
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "developer_skills",
        joinColumns = @JoinColumn(name = "developer_id")
    )
    @Column(name = "skill")
    private List<String> skills = new ArrayList<>();

    @Column(name = "created_at", updatable = false)  // updatable=false: never change on update
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ─── Lifecycle Callbacks ──────────────────────────────────────

    @PrePersist   // Called automatically BEFORE first save (INSERT)
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate    // Called automatically BEFORE every update (UPDATE)
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ─── Constructors ────────────────────────────────────────────

    public Developer() {}    // Required by JPA — must have no-arg constructor

    public Developer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // ─── Getters and Setters ─────────────────────────────────────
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
    public String getLinkedinUrl() { return linkedinUrl; }
    public void setLinkedinUrl(String linkedinUrl) { this.linkedinUrl = linkedinUrl; }
    public List<String> getSkills() { return skills; }
    public void setSkills(List<String> skills) { this.skills = skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}