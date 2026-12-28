package com.devconnect.model;

import jakarta.persistence.*;

/**
 * Skill is a JPA entity mapped to the "skills" table.
 * It represents an entry in DevConnect's global skill catalog
 * (e.g., "Java", "Kubernetes"). Each skill has its own ID.
 */
@Entity
@Table(name = "skills")
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // DB auto-increments the ID
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    public Skill() {}    // Required by JPA — must have no-arg constructor

    public Skill(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
