package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for POST /api/v1/developers.
 *
 * Holds only the fields a client is allowed to send when registering.
 * Server-managed fields (developerId, createdAt, updatedAt) and
 * relationships (ownedProjects) are deliberately left out.
 * Skills are sent as a list of skill names.
 */
public class CreateDeveloperRequestDTO {

    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    @Email(message = "Enter a valid email")
    private String email;

    @NotBlank(message = "Phone number is required and must not be blank")
    @Size(min = 8, max = 16, message = "The length of phone number must be between 8 and 16")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @NotBlank(message = "Bio is required and must not be empty")
    @Size(max = 2000, message = "The length of bio must not exceed 2000 characters")
    private String bio;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    // Optional skill names, e.g. ["Java", "Spring Boot"]
    private List<String> skills;

    public CreateDeveloperRequestDTO() {} // Required by Jackson for deserialization

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }
}
