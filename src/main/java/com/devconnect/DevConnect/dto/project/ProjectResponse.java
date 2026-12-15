package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Full project view, returned by create, retrieve-by-id, PUT and PATCH.
 *
 * <p>The owner is a bounded {@link DeveloperSummaryResponse}, which carries no project list, so
 * the response terminates instead of recursing.</p>
 */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        List<String> techStack,
        String repositoryURL,
        ProjectStatus status,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime createdAt,
        DeveloperSummaryResponse developer) {
}
