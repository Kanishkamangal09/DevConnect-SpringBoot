package com.devconnect.service.impl;

import com.devconnect.dto.skill.CreateSkillRequest;
import com.devconnect.dto.skill.SkillResponse;
import com.devconnect.model.Skill;
import com.devconnect.repository.ProjectRepository;
import com.devconnect.repository.SkillRepository;
import com.devconnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SkillServiceImpl stores the skill catalog in PostgreSQL via SkillRepository.
 * Skills are shared rows: many developers and projects can point to the same skill.
 *
 * @Transactional(readOnly = true) on the class: every method runs in a read-only
 * transaction by default; methods that write override it with @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final ProjectRepository projectRepository;

    // Constructor injection — Spring provides both repository beans
    public SkillServiceImpl(SkillRepository skillRepository,
                            ProjectRepository projectRepository) {
        this.skillRepository = skillRepository;
        this.projectRepository = projectRepository;
    }

    @Override
    @Transactional
    public SkillResponse addSkill(CreateSkillRequest request) {
        // name/category are already validated (@NotBlank) by @Valid in the controller
        Skill saved = createSkill(request.getName(), request.getCategory(), request.getDescription());
        return SkillResponse.from(saved);
    }

    @Override
    @Transactional
    public SkillResponse addSkill(String name) {
        if (name == null || name.isBlank()) {
            // RuntimeException for now — proper custom exceptions come in Lecture 7
            throw new RuntimeException("Skill name is required");
        }
        return SkillResponse.from(createSkill(name, null, null));
    }

    @Override
    public List<SkillResponse> getAllSkills() {
        return skillRepository.findAll()        // SELECT * FROM skills
                .stream()
                .map(SkillResponse::from)
                .toList();
    }

    @Override
    public List<SkillResponse> getSkillsByCategory(String category) {
        return skillRepository.findByCategory(category)   // SELECT * FROM skills WHERE category = ?
                .stream()
                .map(SkillResponse::from)
                .toList();
    }

    @Override
    @Transactional
    public void deleteSkill(Long id) {
        Skill skill = skillRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Skill not found with id: " + id));

        // A skill linked to developers or projects can't be deleted:
        // the rows in developer_skills / project_tech_stack point to it (foreign keys)
        if (!skill.getDevelopers().isEmpty() || projectRepository.existsByTechStack_Id(id)) {
            throw new IllegalStateException("Skill is in use and cannot be deleted: " + skill.getName());
        }

        skillRepository.delete(skill);
        // Hibernate generates: DELETE FROM skills WHERE id = ?
    }

    @Override
    @Transactional
    public Skill findOrCreateSkill(String name) {
        String trimmedName = name.trim();
        return skillRepository.findByNameIgnoreCase(trimmedName)
            .orElseGet(() -> skillRepository.save(new Skill(trimmedName, null)));
    }

    @Override
    public List<Skill> findSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }

        // findAllById generates: SELECT * FROM skills WHERE id IN (?, ?, ...)
        List<Skill> skills = skillRepository.findAllById(skillIds);

        // findAllById silently skips IDs that don't exist — report them instead
        List<Long> missingIds = skillIds.stream()
            .filter(id -> skills.stream().noneMatch(s -> s.getId().equals(id)))
            .distinct()
            .toList();
        if (!missingIds.isEmpty()) {
            throw new IllegalArgumentException("Skill IDs not found: " + missingIds);
        }
        return skills;
    }

    // ─── Helpers ──────────────────────────────────────────────────

    /** Creates a catalog skill after checking the name isn't taken (case-insensitive). */
    private Skill createSkill(String name, String category, String description) {
        String trimmedName = name.trim();

        // Skill names are unique (uk_skills_name), so check first for a clear error
        if (skillRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new IllegalStateException("Skill already exists: " + trimmedName);
        }

        Skill skill = new Skill(trimmedName, category != null ? category.trim() : null);
        skill.setDescription(description);

        // save() generates: INSERT INTO skills (category, description, name) VALUES (?, ?, ?)
        return skillRepository.save(skill);
    }
}
