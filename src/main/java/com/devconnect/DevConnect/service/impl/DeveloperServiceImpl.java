package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;


@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final Map<Long, Developer> developerStore = new ConcurrentHashMap<>();
    private final AtomicLong counter = new AtomicLong(1);

    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developerStore.values());
    }

    public Developer getDeveloperById(Long developerId) {
        if (!developerStore.containsKey(developerId)) {
            return new Developer();
        }
        return developerStore.get(developerId);
    }

    public List<Developer> getDeveloperBySkill(String skill) {
        List<Developer> filteredDevelopers = new ArrayList<>();

        developerStore.values().forEach(developer -> {
            if (developer.getSkills().contains(skill)) {
                filteredDevelopers.add(developer);
            }
        });

        return filteredDevelopers;
    }

    public Developer createDeveloper(Developer newDeveloper) {

        // Preventing the creation of an already existing developer
        if (getDeveloperByEmail(newDeveloper.getEmail()) != null ||  getDeveloperByPhoneNumber(newDeveloper.getPhoneNumber()) != null) {
            return null;
        }

        newDeveloper.setDeveloperId(counter.getAndIncrement());
        if (newDeveloper.getDeveloperId() > 3) {
            newDeveloper.addSkill("React");
            newDeveloper.addSkill("Java");
        }
        newDeveloper.addSkill("JS");
        newDeveloper.addSkill("Python");
        newDeveloper.addSkill("LangGraph");
        developerStore.put(newDeveloper.getDeveloperId(), newDeveloper);

        return newDeveloper;
    }

    public Developer getDeveloperByEmail(String email) {
        for (Developer developer : developerStore.values()) {
            if (developer.getEmail().equals(email)) {
                return developer;
            }
        }
        return null;
    }

    public Developer getDeveloperByPhoneNumber(String phoneNumber) {
        for (Developer developer : developerStore.values()) {
            if (developer.getPhoneNumber().equals(phoneNumber)) {
                return developer;
            }
        }
        return null;
    }

}
