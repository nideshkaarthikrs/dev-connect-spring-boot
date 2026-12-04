package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    public Project createProject(Project newProject) {
        newProject.setProjectId(counter.getAndIncrement());
        projectStore.put(newProject.getProjectId(), newProject);
        return newProject;
    }

    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    public List<Project> getProjectsBySkill(String skill) {
        ArrayList<Project> filteredProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getSkills().contains(skill)) {
                filteredProjects.add(project);
            }
        }
        return filteredProjects;
    }

    public Project getProjectById(Long projectId) {
        for (Project project : projectStore.values()) {
            if (project.getProjectId().equals(projectId)) {
                return project;
            }
        }
        return null;
    }

    public List<Project> getAllProjectsForDeveloper(Long developerId) {
        ArrayList<Project> filteredProjects = new ArrayList<>();
        for (Project project : projectStore.values()) {
            if (project.getOwnerId().equals(developerId)) {
                filteredProjects.add(project);
            }
        }
        return filteredProjects;
    }

    public Project replaceProject(Long id, Project project) {
        if (!projectStore.containsKey(id)) {
            return null;
        }

        project.setProjectId(id);
        projectStore.put(id, project);
        return project;
    }

    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        Project project = projectStore.get(id);
        if (project == null) {
            return null;
        }

        for (Map.Entry<String, Object> entry : updatedValues.entrySet()) {
            Object value = entry.getValue();
            switch (entry.getKey()) {
                case "projectTitle" -> project.setProjectTitle((String) value);
                case "description" -> project.setDescription((String) value);
                case "skills" -> {
                    if (value == null) {
                        project.setSkills(null);
                    } else {
                        List<String> skills = new ArrayList<>();
                        for (Object skill : (List<?>) value) {
                            skills.add((String) skill);
                        }
                        project.setSkills(skills);
                    }
                }
                case "ownerId" -> project.setOwnerId(value == null ? null : ((Number) value).longValue());
                case "githubUrl" -> project.setGithubUrl((String) value);
                case "members" -> {
                    if (value == null) {
                        project.setMembers(null);
                    } else {
                        List<Long> members = new ArrayList<>();
                        for (Object member : (List<?>) value) {
                            members.add(((Number) member).longValue());
                        }
                        project.setMembers(members);
                    }
                }
            }
        }

        return project;
    }
}
