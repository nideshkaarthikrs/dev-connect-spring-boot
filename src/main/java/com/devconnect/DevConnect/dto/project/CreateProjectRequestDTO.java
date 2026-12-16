package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 *
 * Holds only the fields a client is allowed to send when creating a project.
 * Server-managed fields (id, createdAt, updatedAt) and relationships (members) are
 * deliberately left out. The owner is sent as ownerId and is added as an OWNER member.
 * The tech stack is sent as a list of skill names.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotNull(message = "Owner id is required")
    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    // Optional skill names, e.g. ["Java", "PostgreSQL"]
    private List<String> techStack;

    public CreateProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getOwnerId() { return ownerId; }
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
}
