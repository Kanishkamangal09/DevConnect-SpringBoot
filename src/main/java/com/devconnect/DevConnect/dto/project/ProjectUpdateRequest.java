package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Body of {@code PUT /api/v1/projects/{id}} — a full replacement.
 *
 * <p>Every client-settable field is overwritten with what is sent, so a field left out is set to
 * {@code null} and an omitted {@code techStack} clears the list. {@code id} and {@code createdAt}
 * are preserved. Reassigning {@code developerId} moves the project to another developer.</p>
 */
public record ProjectUpdateRequest(
        String title,
        String description,
        List<String> techStack,
        String repositoryURL,
        ProjectStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Long developerId) {
}
