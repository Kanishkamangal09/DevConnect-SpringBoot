package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Body of {@code PATCH /api/v1/projects/{id}} — a partial update.
 *
 * <p>Every field is optional and an omitted field stays unchanged.</p>
 *
 * <p><strong>Explicit nulls:</strong> as with
 * {@link com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest}, an explicit {@code null}
 * is treated the same as an omitted field and leaves the current value alone. Send {@code ""} to
 * clear a text field and {@code []} to clear {@code techStack}.</p>
 */
public record ProjectPatchRequest(
        String title,
        String description,
        List<String> techStack,
        String repositoryURL,
        ProjectStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Long developerId) {
}
