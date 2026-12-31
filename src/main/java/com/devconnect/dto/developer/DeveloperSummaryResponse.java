package com.devconnect.dto.developer;

import com.devconnect.model.Developer;

/**
 * Minimal developer data — just an ID and a name (DC-65).
 *
 * Used wherever another response needs to point at a developer without
 * including their whole profile, e.g. a project's owner or its members:
 *
 *   "ownerSummary": { "id": 1, "name": "Riya Sharma" }
 *
 * Using the same small object everywhere keeps the API consistent:
 * nested entities are always objects, never ad-hoc "ownerId"/"ownerName" pairs.
 */
public class DeveloperSummaryResponse {

    private Long id;
    private String name;

    public DeveloperSummaryResponse() {
    }

    public static DeveloperSummaryResponse from(Developer developer) {
        DeveloperSummaryResponse summary = new DeveloperSummaryResponse();
        summary.id = developer.getId();
        summary.name = developer.getName();
        return summary;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
