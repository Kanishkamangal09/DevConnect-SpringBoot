package com.devconnect.model;

/**
 * Skill represents an entry in DevConnect's global skill catalog
 * (e.g., "Java", "Kubernetes"). Each skill has its own ID.
 */
public class Skill {

    private Long id;
    private String name;

    public Skill() {}

    public Skill(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
