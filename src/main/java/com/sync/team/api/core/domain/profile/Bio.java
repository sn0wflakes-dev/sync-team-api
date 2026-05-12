package com.sync.team.api.core.domain.profile;

import com.sync.team.api.core.exception.ProfileException;

public record Bio(String value) {
    
    public Bio {
        validateBio(value);
    }
    
    public static Bio of(String value) {
        return new Bio(value);
    }
    
    private void validateBio(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ProfileException("Bio cannot be null or empty");
        }
        
        if (value.length() > 1000) {
            throw new ProfileException("Bio cannot exceed 1000 characters");
        }
    }
}