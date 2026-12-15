package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Full developer view, returned by create, retrieve-by-id, PUT and PATCH.
 *
 * <p>Related projects appear as bounded {@link ProjectSummaryResponse} items rather than nested
 * entities, so the response never cycles back into the developer.</p>
 */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInURL,
        String githubURL,
        Double yearsOfExperience,
        LocalDateTime createdAt,
        List<ProjectSummaryResponse> projects) {
}
