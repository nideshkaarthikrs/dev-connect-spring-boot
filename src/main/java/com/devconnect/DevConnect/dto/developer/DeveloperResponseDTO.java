package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response body for developer endpoints.
 * Exposes scalar profile fields, skill names and a count of the developer's projects.
 */
public class DeveloperResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Double yearsOfExperience;
    private String linkedInUrl;
    private String githubUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> skills = new ArrayList<>();
    private int activeProjectCount;

    public DeveloperResponseDTO() {}

    public DeveloperResponseDTO(List<String> skills) {
        this.skills = skills;
    }

    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.linkedInUrl = developer.getLinkedInURL();
        response.githubUrl = developer.getGitHubURL();
        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                response.skills.add(skill.getName());
            }
            java.util.Collections.sort(response.skills);
        }
        response.activeProjectCount = developer.getActiveProjectCount();
        return response;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getBio() { return bio; }
    public Double getYearsOfExperience() { return yearsOfExperience; }
    public String getLinkedInUrl() { return linkedInUrl; }
    public String getGithubUrl() { return githubUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<String> getSkills() { return skills; }
    public int getActiveProjectCount() { return activeProjectCount; }
}
