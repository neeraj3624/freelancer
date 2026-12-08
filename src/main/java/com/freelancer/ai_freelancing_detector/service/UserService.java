package com.freelancer.ai_freelancing_detector.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.Role;
import com.freelancer.ai_freelancing_detector.repository.ProjectRepository;
import com.freelancer.ai_freelancing_detector.repository.SkillRepository;
import com.freelancer.ai_freelancing_detector.repository.UserRepository;
import com.freelancer.ai_freelancing_detector.security.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final SkillRepository skillRepository;
	private final ProjectRepository projectRepository;
    private final SecurityUtil securityUtil;

	public User register(User user) {

		if (userRepository.existsByEmail(user.getEmail()))
			throw new RuntimeException("Email already exists");

		user.setPassword(passwordEncoder.encode(user.getPassword()));
		user.setName(user.getFirstName() + " " + user.getLastName());
		return userRepository.save(user);
	}

	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	public List<User> getAllCandidates() {
		return userRepository.findByRole(Role.DEVELOPER);
	}

	public User getById(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
	}

	public List<Project> getClientProjects() {
		return projectRepository.findByOwnerId(securityUtil.getCurrentUserId());
	}

	public Object getApplicants() {
		// TODO Auto-generated method stub
		return null;
	}

	public void save(User existingUser, User updatedUser) {
		
		existingUser.setFirstName(updatedUser.getFirstName());
		existingUser.setLastName(updatedUser.getLastName());
		existingUser.setName(updatedUser.getFirstName() + " " + updatedUser.getLastName());
		existingUser.setPhone(updatedUser.getPhone());
		existingUser.setAddress(updatedUser.getAddress());
		existingUser.setBio(updatedUser.getBio());
		existingUser.setGithubUrl(updatedUser.getGithubUrl());
		 // convert IDs → Skill
		System.out.println(updatedUser.getSkillIds());
	    List<Skill> skills = skillRepository.findAllById(updatedUser.getSkillIds());
	    
		existingUser.setSkills(skills);
		userRepository.save(existingUser);
	}
}