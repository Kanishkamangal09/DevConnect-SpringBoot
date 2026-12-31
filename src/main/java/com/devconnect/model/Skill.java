package com.devconnect.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "skills",
       uniqueConstraints = @UniqueConstraint(columnNames = "name",
                                             name = "uk_skills_name"))
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;         // e.g., "Java", "Spring Boot", "React"

    @Column(length = 50)
    private String category;     // e.g., "Backend", "Frontend", "DevOps", "Database"

    @Column(length = 500)
    private String description;  // optional, e.g. "Statically typed JVM language" (DC-61)

    // Inverse side of the M:M with Developer
    // @JsonIgnore prevents infinite recursion during JSON serialization:
    // Developer → skills → Skill → developers → Developer → ...
    @ManyToMany(mappedBy = "skills")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Developer> developers = new ArrayList<>();

    public Skill() {}

    public Skill(String name, String category) {
        this.name = name;
        this.category = category;
    }

    /**
     * Lets JSON requests send a skill as plain text:
     *   "skills": ["Java", "Spring Boot"]
     * as well as the full object form:
     *   "skills": [{"name": "Java", "category": "Backend"}]
     * The service then looks up (or creates) the real Skill row by name.
     */
    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Skill fromName(String name) {
        return new Skill(name, null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Developer> getDevelopers() { return developers; }
}