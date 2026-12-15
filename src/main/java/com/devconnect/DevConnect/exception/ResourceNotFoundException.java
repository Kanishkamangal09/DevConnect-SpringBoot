package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a requested record does not exist.
 *
 * <p>{@code @ResponseStatus} maps it straight to 404 NOT FOUND, so controllers stay free of
 * lookup-and-branch code. This is declarative status mapping, not the global exception handling
 * that is out of scope for this lab.</p>
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException developer(Long id) {
        return new ResourceNotFoundException("Developer not found with id " + id);
    }

    public static ResourceNotFoundException project(Long id) {
        return new ResourceNotFoundException("Project not found with id " + id);
    }
}
