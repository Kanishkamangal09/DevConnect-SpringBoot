package com.devconnect.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)    // store as "OPEN" not 0
    @Column(nullable = false, length = 20)
    private ProjectStatus status = ProjectStatus.OPEN;

    // ─── Many-to-One with Developer (owner) ──────────────────────
    // @JsonIgnore: with LAZY loading, "owner" is a Hibernate placeholder (proxy)
    // that Jackson cannot turn into JSON. We expose just the owner's ID instead.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnore
    private Developer owner;

    // Not a database column (@Transient). Used only for JSON:
    //   request:  {"ownerId": 1}  → the service looks up Developer 1 and sets "owner"
    //   response: "ownerId": 1    → read from the owner relationship
    @Transient
    private Long requestedOwnerId;

    // ─── Many-to-Many with Skill (tech stack) ────────────────────
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "project_tech_stack",
        joinColumns = @JoinColumn(name = "project_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private List<Skill> techStack = new ArrayList<>();

    // ─── One-to-Many with ProjectMember ───────────────────────────
    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<ProjectMember> members = new ArrayList<>();

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "max_team_size")
    private Integer maxTeamSize;          // optional — null means "no limit stated"

    @Column(name = "deadline")
    private LocalDate deadline;           // optional — a DATE column (no time part)

    @Column(name = "repository_url", length = 500)
    private String repositoryUrl;         // optional

    // ─── Lifecycle Callbacks ──────────────────────────────────────

    @PrePersist   // Called automatically BEFORE first save (INSERT)
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = ProjectStatus.OPEN;    // default when the request sends "status": null
        }
    }

    @PreUpdate    // Called automatically BEFORE every update (UPDATE)
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Project() {}

    // Getters and setters...
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public Developer getOwner() { return owner; }
    public void setOwner(Developer owner) { this.owner = owner; }

    // JSON "ownerId" — see requestedOwnerId above
    @JsonProperty("ownerId")
    public Long getOwnerId() { return owner != null ? owner.getId() : requestedOwnerId; }
    @JsonProperty("ownerId")
    public void setOwnerId(Long ownerId) { this.requestedOwnerId = ownerId; }

    public List<Skill> getTechStack() { return techStack; }
    public void setTechStack(List<Skill> techStack) { this.techStack = techStack; }
    public List<ProjectMember> getMembers() { return members; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Integer getMaxTeamSize() { return maxTeamSize; }
    public void setMaxTeamSize(Integer maxTeamSize) { this.maxTeamSize = maxTeamSize; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
}