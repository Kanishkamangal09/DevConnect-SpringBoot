package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperUpdateRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * JPA-backed implementation of {@link DeveloperService}.
 *
 * <p>Each method runs in a transaction, which is what lets the mapper walk lazy associations:
 * {@code spring.jpa.open-in-view} is off, so the persistence context is gone once the method
 * returns.</p>
 */
@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(DeveloperCreateRequest request) {
        if (request.email() != null && developerRepository.existsByEmailIgnoreCase(request.email())) {
            throw new DuplicateResourceException("A developer already exists with email " + request.email());
        }
        if (request.phoneNumber() != null && developerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new DuplicateResourceException(
                    "A developer already exists with phone number " + request.phoneNumber());
        }

        Developer saved = developerRepository.save(developerMapper.toEntity(request));
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        return developerMapper.toSummaryList(developerRepository.findAllWithSkills());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, DeveloperUpdateRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));

        verifyUniqueAgainstOthers(request.email(), request.phoneNumber(), id);

        developerMapper.applyFullUpdate(developer, request);
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse patchDeveloper(Long id, DeveloperPatchRequest request) {
        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.developer(id));

        verifyUniqueAgainstOthers(request.email(), request.phoneNumber(), id);

        developerMapper.applyPatch(developer, request);
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerMapper.toSummaryList(developerRepository.searchBySkill(skill.trim()));
    }

    /**
     * Rejects an email or phone number that belongs to a <em>different</em> developer. Null values
     * are skipped, which is what lets a PATCH omit them, and the {@code AndIdNot} form is what lets
     * a developer keep its own email on an update.
     */
    private void verifyUniqueAgainstOthers(String email, String phoneNumber, Long id) {
        if (email != null && developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Another developer already uses email " + email);
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new DuplicateResourceException("Another developer already uses phone number " + phoneNumber);
        }
    }
}
