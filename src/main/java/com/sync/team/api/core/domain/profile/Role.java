package com.sync.team.api.core.domain.profile;

import com.sync.team.api.core.exception.ProfileException;

public record Role(String value) {
    
    public Role {
        validateRole(value);
    }
    
    public static Role of(String value) {
        return new Role(value);
    }
    
    private void validateRole(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new ProfileException("Role cannot be null or empty");
        }
        
        if (value.length() > 100) {
            throw new ProfileException("Role cannot exceed 100 characters");
        }
    }
}