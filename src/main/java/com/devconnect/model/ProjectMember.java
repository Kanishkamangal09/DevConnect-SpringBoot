package com.devconnect.model;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_members",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"project_id", "developer_id"},
           name = "uk_project_member"
       ))
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MemberRole role = MemberRole.CONTRIBUTOR;

    // Membership state (ACTIVE, INVITED, PENDING, LEFT). Only ACTIVE members are counted.
    // @ColumnDefault: when Hibernate adds this column to an existing table,
    // rows that are already there get 'ACTIVE' instead of NULL.
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @ColumnDefault("'ACTIVE'")
    private MemberStatus status = MemberStatus.ACTIVE;

    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;

    @PrePersist
    protected void onCreate() { joinedAt = LocalDateTime.now(); }

    public ProjectMember() {}

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }
    public MemberRole getRole() { return role; }
    public void setRole(MemberRole role) { this.role = role; }
    public MemberStatus getStatus() { return status; }
    public void setStatus(MemberStatus status) { this.status = status; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
