package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.util.List;

/**
 * Compact project view used in list responses and inside
 * {@link com.devconnect.DevConnect.dto.developer.DeveloperResponse}.
 *
 * <p>The owning developer appears as an id only, which is what keeps a developer response from
 * cycling back into itself through its projects.</p>
 */
public record ProjectSummaryResponse(
        Long id,
        String title,
        ProjectStatus status,
        List<String> techStack,
        Long developerId) {
}
