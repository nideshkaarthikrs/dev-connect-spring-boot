package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PUT /api/v1/projects/{id} (full update).
 *
 * PUT replaces every client-editable field. The required fields must be present;
 * optional fields (githubUrl, techStack) that are omitted or null are CLEARED.
 * The ID, owner and timestamps are server-controlled and cannot be changed here.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    // Replaces the project's whole tech stack; omitted/null clears it
    private List<String> techStack;

    public UpdateProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
}
