package com.freelancer.ai_freelancing_detector.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.repository.SkillRepository;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    // Get all approved skills (for dropdown)
    public List<Skill> getAllApprovedSkills() {
        return skillRepository.findByApprovedTrue();
    }

    // Search skill (autocomplete)
    public List<Skill> searchSkills(String keyword) {
        return skillRepository.findByNameContainingIgnoreCase(keyword);
    }

    // Add skill (smart logic)
    public Skill addSkill(String name) {

        return skillRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Skill skill = Skill.builder()
                            .name(name)
                            .approved(false) // custom skill
                            .build();
                    return skillRepository.save(skill);
                });
    }

    // Admin approves skill
    public Skill approveSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setApproved(true);
        return skillRepository.save(skill);
    }
}