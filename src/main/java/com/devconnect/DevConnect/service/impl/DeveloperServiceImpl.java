package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    // Skill.category is mandatory, and the API only receives skill names
    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(DeveloperResponseDTO::from).orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    public List<DeveloperResponseDTO> getDeveloperBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(DeveloperResponseDTO::from).toList();
    }

    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {

        // Preventing the creation of an already existing developer
        checkNotTakenByAnother(null, request.getEmail(), request.getPhoneNumber());

        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName());
        newDeveloper.setEmail(request.getEmail());
        newDeveloper.setPhoneNumber(request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setYearsOfExperience(request.getYearsOfExperience());
        newDeveloper.setLinkedInURL(request.getLinkedInUrl());
        newDeveloper.setGitHubURL(request.getGithubUrl());
        newDeveloper.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(newDeveloper));
    }

    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        checkNotTakenByAnother(developerId, request.getEmail(), request.getPhoneNumber());

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
        checkNotTakenByAnother(developerId, request.getEmail(), request.getPhoneNumber());

        // Only fields that were sent (non-null) are applied
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    // Throws if the email or phone number belongs to a different developer (developerId is null on create)
    private void checkNotTakenByAnother(Long developerId, String email, String phoneNumber) {
        if (developerRepository.findByEmail(email)
                .filter(other -> !other.getDeveloperId().equals(developerId)).isPresent()) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
        if (developerRepository.findByPhoneNumber(phoneNumber)
                .filter(other -> !other.getDeveloperId().equals(developerId)).isPresent()) {
            throw new DuplicateResourceException("Developer", "phoneNumber", phoneNumber);
        }
    }

    // Reuses skills that already exist (case-insensitive) and creates the missing ones
    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) {
            return new ArrayList<>();
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String name : names) {
            if (name != null && !name.isBlank()) {
                unique.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }
        List<Skill> skills = new ArrayList<>();
        for (String name : unique.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_SKILL_CATEGORY)));
            skills.add(skill);
        }
        return skills;
    }
}
