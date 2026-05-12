package com.sync.team.api.core.domain.team;

import com.sync.team.api.core.exception.TeamException;

import java.util.UUID;

public record TeamId(String value) {
    
    public TeamId {
        if (value == null || value.trim().isEmpty()) {
            throw new TeamException("Team ID cannot be null or empty");
        }
    }
    
    public static TeamId of(String value) {
        return new TeamId(value);
    }
    
    public static TeamId generate() {
        return new TeamId(UUID.randomUUID().toString());
    }
    
    public UUID getValue() {
        return UUID.fromString(value);
    }
}