package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectUpdateRequest;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * JPA-backed implementation of {@link ProjectService}.
 *
 * <p>Related developer ids are resolved through {@link DeveloperRepository} before being assigned,
 * so a project is never attached to a developer that does not exist.</p>
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectCreateRequest request) {
        if (request.developerId() == null) {
            throw new ResourceNotFoundException("A project requires a developerId");
        }
        Developer developer = requireDeveloper(request.developerId());

        if (request.title() != null
                && projectRepository.existsByDeveloperIdAndTitleIgnoreCase(developer.getId(), request.title())) {
            throw new DuplicateResourceException(
                    "Developer " + developer.getId() + " already has a project titled " + request.title());
        }

        Project project = projectMapper.toEntity(request);
        // Wires both sides, so the developer's own project list is correct straight away.
        developer.addProject(project);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return projectMapper.toSummaryList(projectRepository.findAllWithTechStack());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.project(id));
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long id, ProjectUpdateRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.project(id));

        // On a full replace an absent developerId would orphan the project, so the current owner
        // is kept in that case; sending one moves the project to that developer.
        Developer developer = request.developerId() != null
                ? requireDeveloper(request.developerId())
                : project.getDeveloper();

        verifyTitleFreeForDeveloper(developer.getId(), request.title(), id);

        projectMapper.applyFullUpdate(project, request);
        reassign(project, developer);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse patchProject(Long id, ProjectPatchRequest request) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.project(id));

        // null here means "leave the owner alone"; the mapper skips it.
        Developer developer = request.developerId() != null ? requireDeveloper(request.developerId()) : null;

        Long owningDeveloperId = developer != null ? developer.getId() : project.getDeveloper().getId();
        verifyTitleFreeForDeveloper(owningDeveloperId, request.title(), id);

        projectMapper.applyPatch(project, request);
        if (developer != null) {
            reassign(project, developer);
        }
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsByTechSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectMapper.toSummaryList(projectRepository.searchByTechSkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectsByDeveloperId(Long developerId) {
        // Checked first so an unknown developer answers 404 rather than an empty list, which would
        // otherwise be indistinguishable from a developer who simply has no projects.
        if (!developerRepository.existsById(developerId)) {
            throw ResourceNotFoundException.developer(developerId);
        }
        return projectMapper.toSummaryList(projectRepository.findByDeveloperId(developerId));
    }

    /**
     * Moves a project to {@code developer}, keeping both sides of the relationship in step: the
     * previous owner drops it from its list before the new owner takes it on. A no-op when the
     * owner is unchanged.
     */
    private void reassign(Project project, Developer developer) {
        Developer current = project.getDeveloper();
        if (current != null && current.getId().equals(developer.getId())) {
            return;
        }
        if (current != null) {
            current.removeProject(project);
        }
        developer.addProject(project);
    }

    private Developer requireDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> ResourceNotFoundException.developer(developerId));
    }

    /** Rejects a title already used by another project of the same developer. */
    private void verifyTitleFreeForDeveloper(Long developerId, String title, Long projectId) {
        if (title != null
                && projectRepository.existsByDeveloperIdAndTitleIgnoreCaseAndIdNot(developerId, title, projectId)) {
            throw new DuplicateResourceException(
                    "Developer " + developerId + " already has another project titled " + title);
        }
    }
}
