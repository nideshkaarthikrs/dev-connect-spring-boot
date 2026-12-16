package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Response body for project endpoints.
 * Exposes scalar project fields, the owner's id and the tech stack as skill names.
 * The owner entity and the members are deliberately not included.
 */
public class ProjectResponseDTO {

    private Long id;
    private String projectTitle;
    private String description;
    private Long ownerId;
    private String githubUrl;
    private List<String> techStack = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {}

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.ownerId = project.getOwnerId();
        response.githubUrl = project.getGithubUrl();
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                response.techStack.add(skill.getName());
            }
            Collections.sort(response.techStack);
        }
        return response;
    }

    public Long getId() { return id; }
    public String getProjectTitle() { return projectTitle; }
    public String getDescription() { return description; }
    public Long getOwnerId() { return ownerId; }
    public String getGithubUrl() { return githubUrl; }
    public List<String> getTechStack() { return techStack; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
