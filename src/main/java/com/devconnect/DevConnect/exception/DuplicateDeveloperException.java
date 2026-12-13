package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Thrown when an update would give a developer an email or phone number another developer uses. HTTP 409. */
@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateDeveloperException extends RuntimeException {
    public DuplicateDeveloperException(String message) {
        super(message);
    }
}
