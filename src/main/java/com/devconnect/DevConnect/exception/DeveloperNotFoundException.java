package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Thrown when a developer ID does not exist. Spring maps it to HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class DeveloperNotFoundException extends RuntimeException {
    public DeveloperNotFoundException(Long id) {
        super("Developer not found with id " + id);
    }
}
