package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public Project createProject(Project newProject) {
        return projectRepository.save(newProject);
    }

    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> getProjectsBySkill(String skill) {
        return projectRepository.getProjectsBySkill(skill);
    }

    public Project getProjectById(Long projectId) {
        return projectRepository.findById(projectId).orElse(null);
    }

    public List<Project> getAllProjectsForDeveloper(Long developerId) {
        return projectRepository.findByOwnerId(developerId);
    }

    public Project replaceProject(Long id, Project project) {
        if (!projectRepository.existsById(id)) {
            return null;
        }

        project.setProjectId(id);
        return projectRepository.save(project);
    }

    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project project = projectRepository.findById(id).orElse(null);
        if (project == null) {
            return null;
        }

        for (Map.Entry<String, Object> entry : updatedValues.entrySet()) {
            Object value = entry.getValue();
            switch (entry.getKey()) {
                case "projectTitle" -> project.setProjectTitle((String) value);
                case "description" -> project.setDescription((String) value);
                case "techStack" -> {
                    if (value == null) {
                        project.setTechStack(null);
                    } else {
                        List<Skill> skills = new ArrayList<>();
                        for (Object item : (List<?>) value) {
                            Skill skill = new Skill();
                            skill.setId(((Number) ((Map<?, ?>) item).get("id")).longValue());
                            skills.add(skill);
                        }
                        project.setTechStack(skills);
                    }
                }
                case "ownerId" -> project.setOwnerId(value == null ? null : ((Number) value).longValue());
                case "githubUrl" -> project.setGithubUrl((String) value);
            }
        }

        return projectRepository.save(project);
    }
}
