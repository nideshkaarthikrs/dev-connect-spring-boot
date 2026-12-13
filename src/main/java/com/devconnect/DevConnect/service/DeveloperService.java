package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.DeveloperNotFoundException if the ID does not exist */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @return the created developer, or null if the email or phone number is already registered */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    /**
     * Full update (PUT).
     * @throws com.devconnect.DevConnect.exception.DeveloperNotFoundException unknown ID
     * @throws com.devconnect.DevConnect.exception.DuplicateDeveloperException email/phone used by someone else
     */
    DeveloperResponseDTO updateDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    /**
     * Partial update (PATCH): only non-null fields are applied.
     * @throws com.devconnect.DevConnect.exception.DeveloperNotFoundException unknown ID
     * @throws com.devconnect.DevConnect.exception.DuplicateDeveloperException email/phone used by someone else
     */
    DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
