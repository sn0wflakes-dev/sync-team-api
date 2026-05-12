package com.sync.team.api.core.exception;

public class ProfileException extends DomainException {
    
    public ProfileException(String message) {
        super("PROFILE_ERROR", message);
    }
}