package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of {@code PUT /api/v1/developers/{id}} — a full replacement.
 *
 * <p>Every client-settable field is overwritten with what is sent here, so a field left out of the
 * body is set to {@code null} (and {@code skills} left out clears the list). Send the complete
 * profile. For a field-by-field edit use {@code PATCH} and
 * {@link DeveloperPatchRequest} instead.</p>
 *
 * <p>This is kept separate from {@link DeveloperCreateRequest} because the two contracts differ in
 * meaning even where the field lists agree: create establishes a profile, this one replaces one
 * while preserving its {@code id} and {@code createdAt}.</p>
 */
public record DeveloperUpdateRequest(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInURL,
        String githubURL,
        Double yearsOfExperience) {
}
