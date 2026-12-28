package com.devconnect.service.impl;

import com.devconnect.model.Skill;
import com.devconnect.repository.SkillRepository;
import com.devconnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SkillServiceImpl stores the skill catalog in PostgreSQL via SkillRepository.
 * No more in-memory HashMap — skills survive restarts.
 */
@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    // Constructor injection — Spring provides the SkillRepository bean
    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public Skill addSkill(String name) {
        if (name == null || name.isBlank()) {
            // RuntimeException for now — proper custom exceptions come in Lecture 7
            throw new RuntimeException("Skill name is required");
        }

        // save() generates: INSERT INTO skills (name) VALUES (?)  — the DB assigns the id
        return skillRepository.save(new Skill(name.trim()));
    }

    @Override
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
        // Hibernate generates: SELECT * FROM skills
    }

    @Override
    @Transactional
    public void deleteSkill(Long id) {
        if (!skillRepository.existsById(id)) {
            throw new RuntimeException("Skill not found with id: " + id);
        }
        skillRepository.deleteById(id);
        // Hibernate generates: DELETE FROM skills WHERE id = ?
    }
}
