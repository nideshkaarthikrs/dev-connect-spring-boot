package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProjectServiceImpl implements ProjectService {

    // Skill.category is mandatory, and the API only receives skill names
    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        Project newProject = new Project();
        newProject.setProjectTitle(request.getProjectTitle());
        newProject.setDescription(request.getDescription());
        newProject.setOwnerId(owner.getDeveloperId());
        newProject.setGithubUrl(request.getGithubUrl());
        newProject.setTechStack(resolveSkills(request.getTechStack()));
        // The owner is also recorded as an OWNER member of the project
        newProject.addMember(new ProjectMember(owner, newProject, ProjectMemberRole.OWNER));

        return ProjectResponseDTO.from(projectRepository.save(newProject));
    }

    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponseDTO::from).toList();
    }

    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.getProjectsBySkill(skill).stream().map(ProjectResponseDTO::from).toList();
    }

    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectRepository.findById(projectId).map(ProjectResponseDTO::from)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
    }

    public List<ProjectResponseDTO> getAllProjectsForDeveloper(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findAllForDeveloper(developerId).stream().map(ProjectResponseDTO::from).toList();
    }

    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(resolveSkills(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));

        // Only fields that were sent (non-null) are applied
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getTechStack() != null) project.setTechStack(resolveSkills(request.getTechStack()));

        return ProjectResponseDTO.from(projectRepository.save(project));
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
