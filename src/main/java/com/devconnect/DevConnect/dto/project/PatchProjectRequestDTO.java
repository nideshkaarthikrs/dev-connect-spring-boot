package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 *
 * Every field is optional. A field that is omitted OR sent as an explicit null is left
 * unchanged (a plain DTO cannot tell the two apart). A field that is sent is validated
 * and applied. To clear githubUrl or techStack, use PUT; PATCH with "techStack": []
 * replaces the tech stack with an empty one. The owner cannot be changed.
 */
public class PatchProjectRequestDTO {

    @Size(max = 255, message = "Project title must not exceed 255 characters")
    @Pattern(regexp = ".*\\S.*", message = "Project title must not be blank")
    private String projectTitle;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Pattern(regexp = ".*\\S.*", message = "Description must not be blank")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<String> techStack;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String githubUrl) { this.githubUrl = githubUrl; }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> techStack) { this.techStack = techStack; }
}
