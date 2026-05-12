package com.sync.team.api.core.domain.team;

import com.sync.team.api.core.exception.TeamException;

public record TeamName(String value) {
    
    public TeamName {
        if (value == null || value.trim().isEmpty()) {
            throw new TeamException("Team name cannot be null or empty");
        }
        
        if (value.length() > 100) {
            throw new TeamException("Team name cannot exceed 100 characters");
        }
    }
    
    public static TeamName of(String value) {
        return new TeamName(value);
    }
}