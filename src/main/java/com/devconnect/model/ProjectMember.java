package com.devconnect.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * ProjectMember links a Developer to a Project they have joined.
 * Mapped to the "project_members" table.
 *
 * Why a separate entity instead of a plain @ManyToMany?
 * Because the link itself has extra data (role, joinedAt).
 *
 *   Project 1 ──< ProjectMember >── 1 Developer
 */
@Entity
@Table(name = "project_members",
       uniqueConstraints = @UniqueConstraint(columnNames = {"project_id", "developer_id"},
                                             name = "uk_project_members_project_developer"))
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many members belong to one project
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    // Many memberships belong to one developer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Column(length = 50)
    private String role;             // e.g., "Backend Developer", "Designer"

    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() { joinedAt = LocalDateTime.now(); }

    public ProjectMember() {}    // Required by JPA

    public ProjectMember(Project project, Developer developer, String role) {
        this.project = project;
        this.developer = developer;
        this.role = role;
    }

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
