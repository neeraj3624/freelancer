package com.freelancer.ai_freelancing_detector.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.freelancer.ai_freelancing_detector.entity.Skill;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByNameIgnoreCase(String name);

    List<Skill> findByApprovedTrue();

    List<Skill> findByNameContainingIgnoreCase(String keyword);
}