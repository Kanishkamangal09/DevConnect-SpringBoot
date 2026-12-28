package com.devconnect.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Project is a JPA entity mapped to the "projects" table (TICKET-010).
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // DB auto-increments the ID
    private Long id;

    @Column(name = "title", nullable = false, length = 200)     // VARCHAR(200) NOT NULL
    private String title;

    @Column(name = "description", length = 2000)                // VARCHAR(2000), nullable
    private String description;

    @Column(name = "status", nullable = false, length = 20)     // VARCHAR(20) NOT NULL
    @ColumnDefault("'OPEN'")                                     // DB-level DEFAULT 'OPEN'
    private String status;                                       // "OPEN", "IN_PROGRESS", "COMPLETED"

    @Column(name = "owner_id")
    private Long ownerId;                                        // references a Developer by ID

    // Same approach as Developer.skills: stored in a separate table
    // project_tech_stack (project_id, tech)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "project_tech_stack",
        joinColumns = @JoinColumn(name = "project_id")
    )
    @Column(name = "tech")
    private List<String> techStack = new ArrayList<>();

    @Column(name = "created_at", updatable = false)              // never changes after INSERT
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ─── Lifecycle Callbacks ──────────────────────────────────────

    @PrePersist   // Called automatically BEFORE first save (INSERT)
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null || status.isBlank()) {
            status = "OPEN";     // default when the request doesn't send a status
        }
    }

    @PreUpdate    // Called automatically BEFORE every update (UPDATE)
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ─── Constructors ────────────────────────────────────────────

    public Project() {}    // Required by JPA — must have no-arg constructor

    // ─── Getters and Setters ─────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
