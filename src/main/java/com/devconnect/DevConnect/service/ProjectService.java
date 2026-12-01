package com.devconnect.DevConnect.service;


import com.devconnect.DevConnect.model.Project;

import java.util.*;

public interface ProjectService {
    public Project createProject(Project newProject);

    public List<Project> getAllProjects();

    public List<Project> getProjectsBySkill(String skill);

    public Project getProjectById(Long projectId);

    public List<Project> getAllProjectsForDeveloper(Long developerId);

    public Project replaceProject(Long id, Project project);

    public Project updateProject(Long id, Map<String, Object> updatedValues);

}
