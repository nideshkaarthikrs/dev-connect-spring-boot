package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    public ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    public List<ProjectResponseDTO> getAllProjects();

    public List<ProjectResponseDTO> getProjectsBySkill(String skill);

    public ProjectResponseDTO getProjectById(Long projectId);

    public List<ProjectResponseDTO> getAllProjectsForDeveloper(Long developerId);

    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
