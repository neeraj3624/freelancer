package com.freelancer.ai_freelancing_detector.entity;

import java.util.ArrayList;
import java.util.List;

import com.freelancer.ai_freelancing_detector.enums.Role;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Transient;

@Entity
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;
	private String email;
	private String password;

	@Enumerated(EnumType.STRING)
	private Role role;

	private String firstName;
	private String lastName;
	private String phone;
	private String address;
	private String bio;
	private String githubUrl;

	@ManyToMany(fetch = FetchType.EAGER)
	private List<Skill> skills = new ArrayList<Skill>();

	@Transient
	private List<Long> skillIds = new ArrayList<>();

	// ===== Constructor =====
	public User() {}

	// ===== Getters =====
	public Long getId() { return id; }
	public String getName() { return name; }
	public String getEmail() { return email; }
	public String getPassword() { return password; }
	public Role getRole() { return role; }
	public String getFirstName() { return firstName; }
	public String getLastName() { return lastName; }
	public String getPhone() { return phone; }
	public String getAddress() { return address; }
	public String getBio() { return bio; }
	public String getGithubUrl() { return githubUrl; }
	public List<Skill> getSkills() { return skills; }
	public List<Long> getSkillIds() { return skillIds; }

	// ===== Setters =====
	public void setId(Long id) { this.id = id; }
	public void setName(String name) { this.name = name; }
	public void setEmail(String email) { this.email = email; }
	public void setPassword(String password) { this.password = password; }
	public void setRole(Role role) { this.role = role; }
	public void setFirstName(String firstName) { this.firstName = firstName; }
	public void setLastName(String lastName) { this.lastName = lastName; }
	public void setPhone(String phone) { this.phone = phone; }
	public void setAddress(String address) { this.address = address; }
	public void setBio(String bio) { this.bio = bio; }
	public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
	public void setSkills(List<Skill> skills) { this.skills = skills; }
	public void setSkillIds(List<Long> skillIds) { this.skillIds = skillIds; }
}