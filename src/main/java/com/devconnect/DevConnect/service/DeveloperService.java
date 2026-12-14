package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    public List<DeveloperResponseDTO> getAllDevelopers();

    public DeveloperResponseDTO getDeveloperById(Long developerId);

    public List<DeveloperResponseDTO> getDeveloperBySkill(String skill);

    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    public DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
