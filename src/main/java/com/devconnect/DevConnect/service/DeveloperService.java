package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperUpdateRequest;

import java.util.List;

/**
 * Developer use cases.
 *
 * <p>The contract is stated in DTOs so that controllers never hold an entity and the persistence
 * model can change without changing the API. Missing records and uniqueness violations are
 * signalled by exception rather than by a null or empty return, so callers cannot ignore them.</p>
 */
public interface DeveloperService {

    /**
     * Creates a developer profile.
     *
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if the email or phone
     *                                                                       number is already in use
     */
    DeveloperResponse createDeveloper(DeveloperCreateRequest request);

    /** All developer profiles, as compact summaries. Empty list when there are none. */
    List<DeveloperSummaryResponse> getAllDevelopers();

    /**
     * One developer profile, with its projects.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no such developer
     */
    DeveloperResponse getDeveloperById(Long id);

    /**
     * Replaces every client-settable field (PUT). The id and createdAt are preserved.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException  if no such developer
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if the new email or
     *                                                                       phone number belongs to another developer
     */
    DeveloperResponse replaceDeveloper(Long id, DeveloperUpdateRequest request);

    /**
     * Applies only the fields present in the request (PATCH); omitted fields stay unchanged.
     *
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException  if no such developer
     * @throws com.devconnect.DevConnect.exception.DuplicateResourceException if the new email or
     *                                                                       phone number belongs to another developer
     */
    DeveloperResponse patchDeveloper(Long id, DeveloperPatchRequest request);

    /** Developers having the given skill, matched without regard to case. Empty list when none. */
    List<DeveloperSummaryResponse> getDevelopersBySkill(String skill);
}
