package com.devconnect.service.impl;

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
 */
@Service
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
    public Skill addSkill(String name) {
        return addSkill(name, null);
    }

    @Override
    @Transactional
    public Skill addSkill(String name, String category) {
        if (name == null || name.isBlank()) {
            // RuntimeException for now — proper custom exceptions come in Lecture 7
            throw new RuntimeException("Skill name is required");
        }

        String trimmedName = name.trim();

        // Skill names are unique (uk_skills_name), so check first for a clear error
        if (skillRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new IllegalStateException("Skill already exists: " + trimmedName);
        }

        // save() generates: INSERT INTO skills (category, name) VALUES (?, ?)
        return skillRepository.save(new Skill(trimmedName, category));
    }

    @Override
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
        // Hibernate generates: SELECT * FROM skills
    }

    @Override
    public List<Skill> getSkillsByCategory(String category) {
        return skillRepository.findByCategory(category);
        // Hibernate generates: SELECT * FROM skills WHERE category = ?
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
}
