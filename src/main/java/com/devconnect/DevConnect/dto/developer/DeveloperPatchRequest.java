package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of {@code PATCH /api/v1/developers/{id}} — a partial update.
 *
 * <p>Every field is optional. A field that is omitted stays unchanged.</p>
 *
 * <p><strong>Explicit nulls:</strong> this API treats an explicit {@code null} the same as an
 * omitted field — it leaves the current value alone. Distinguishing "absent" from "sent as null"
 * would need a wrapper type such as {@code JsonNullable} on every field, which is outside the
 * scope of this lab. To clear a value, send an empty string {@code ""}; to clear
 * {@code skills}, send an empty array {@code []}.</p>
 */
public record DeveloperPatchRequest(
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
