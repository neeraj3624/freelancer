package com.freelancer.ai_freelancing_detector.controller;

import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillService skillService;

    // Show form
    @GetMapping("/form")
    public String showSkillForm(Model model) {
        List<Skill> skills = skillService.getAllApprovedSkills();
        model.addAttribute("skills", skills);
        return "skill-form";
    }

    // Handle form submit
    @PostMapping("/add")
    public String addSkill(@RequestParam("skillName") String skillName) {
        skillService.addSkill(skillName);
        return "redirect:/skills/form";
    }
}