package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Body of {@code POST /api/v1/projects}.
 *
 * <p>The owning developer is named by id, not by a nested object, so the request never carries an
 * entity graph.</p>
 *
 * @param title         project title; required, and unique per developer
 * @param description   free text, up to 2000 characters
 * @param techStack     technologies used; omit or send {@code null} for none
 * @param repositoryURL source repository URL
 * @param status        one of PLANNING, IN_PROGRESS, COMPLETED, ON_HOLD; defaults to PLANNING
 * @param startDate     ISO date, e.g. {@code 2026-01-15}
 * @param endDate       ISO date
 * @param developerId   id of the owning developer; required and must already exist
 */
public record ProjectCreateRequest(
        String title,
        String description,
        List<String> techStack,
        String repositoryURL,
        ProjectStatus status,
        LocalDate startDate,
        LocalDate endDate,
        Long developerId) {
}
