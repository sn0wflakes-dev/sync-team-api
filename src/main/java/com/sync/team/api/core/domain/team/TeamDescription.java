package com.sync.team.api.core.domain.team;

import com.sync.team.api.core.exception.TeamException;

public record TeamDescription(String value) {
    
    public TeamDescription {
        if (value == null || value.trim().isEmpty()) {
            throw new TeamException("Team description cannot be null or empty");
        }
        
        if (value.length() > 1000) {
            throw new TeamException("Team description cannot exceed 1000 characters");
        }
    }
    
    public static TeamDescription of(String value) {
        return new TeamDescription(value);
    }
}