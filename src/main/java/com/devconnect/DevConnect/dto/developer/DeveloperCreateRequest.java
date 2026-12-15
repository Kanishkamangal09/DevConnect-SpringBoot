package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of {@code POST /api/v1/developers}.
 *
 * <p>Carries only the fields a client is allowed to set. {@code id} and {@code createdAt} are
 * deliberately absent: both are server-controlled.</p>
 *
 * @param name              display name; required
 * @param email             unique across all developers; required
 * @param phoneNumber       unique across all developers; required
 * @param bio               free text, up to 1000 characters
 * @param city              city the developer is based in
 * @param skills            skill names; omit or send {@code null} for none
 * @param linkedInURL       LinkedIn profile URL
 * @param githubURL         GitHub profile URL
 * @param yearsOfExperience years of professional experience
 */
public record DeveloperCreateRequest(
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
