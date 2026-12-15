package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Compact developer view used in list responses and wherever a developer is referenced from
 * another resource.
 *
 * <p>It stops short of the project list on purpose: that keeps list endpoints to a bounded number
 * of queries and keeps responses free of recursive entity graphs.</p>
 */
public record DeveloperSummaryResponse(
        Long id,
        String name,
        String email,
        String city,
        List<String> skills,
        Double yearsOfExperience) {
}
