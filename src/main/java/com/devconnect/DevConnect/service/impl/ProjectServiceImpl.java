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
        return null;
    }

    public Project updateProject(Long id, Map<String, Object> updatedValues) {
        return null;
    }
}
