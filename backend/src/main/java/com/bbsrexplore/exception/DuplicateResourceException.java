package com.bbsrexplore.exception;

import java.util.Map;

public class DuplicateResourceException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public DuplicateResourceException(String message) {
        super(message);
        this.fieldErrors = Map.of();
    }

    public DuplicateResourceException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors != null ? fieldErrors : Map.of();
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
