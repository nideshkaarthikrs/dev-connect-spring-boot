package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DeveloperNotFoundException;
import com.devconnect.DevConnect.exception.DuplicateDeveloperException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    // Skill.category is mandatory, and the API only receives skill names
    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {

        // Preventing the creation of an already existing developer
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            return null;
        }

        // Map the client-supplied fields onto a new entity; server-managed fields are set by JPA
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

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureUnique(developerId, request.getEmail(), request.getPhoneNumber());

        // Full replace of every client-editable field; ID and createdAt are untouched
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureUnique(developerId, request.getEmail(), request.getPhoneNumber());

        // Only fields that were sent (non-null) are applied; everything else stays as it was
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getSkills() != null) developer.setSkills(resolveSkills(request.getSkills()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new DeveloperNotFoundException(developerId));
    }

    /** Rejects an email or phone number that already belongs to a different developer. Null values are skipped. */
    private void ensureUnique(Long developerId, String email, String phoneNumber) {
        if (email != null && developerRepository.findByEmail(email)
                .filter(other -> !other.getDeveloperId().equals(developerId)).isPresent()) {
            throw new DuplicateDeveloperException("Email is already registered to another developer");
        }
        if (phoneNumber != null && developerRepository.findByPhoneNumber(phoneNumber)
                .filter(other -> !other.getDeveloperId().equals(developerId)).isPresent()) {
            throw new DuplicateDeveloperException("Phone number is already registered to another developer");
        }
    }

    /** Turns skill names into Skill entities, reusing existing rows (case-insensitive) and creating missing ones. */
    private List<Skill> resolveSkills(List<String> names) {
        if (names == null) {
            return new ArrayList<>();
        }
        // Trim, drop blanks, and de-duplicate case-insensitively while keeping the first spelling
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
