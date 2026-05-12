package com.sync.team.api.core.domain.team;

import com.sync.team.api.core.exception.TeamException;

public record TeamSlot(int current, int max) {
    
    public TeamSlot {
        if (max <= 0) {
            throw new TeamException("Maximum team size must be greater than 0");
        }
        
        if (current < 0) {
            throw new TeamException("Current team size cannot be negative");
        }
        
        if (current > max) {
            throw new TeamException("Current team size cannot exceed maximum size");
        }
    }
    
    public static TeamSlot of(int current, int max) {
        return new TeamSlot(current, max);
    }
    
    public String getSlotDisplay() {
        return current + "/" + max;
    }
    
    public boolean isFull() {
        return current >= max;
    }
    
    public boolean hasAvailableSlot() {
        return current < max;
    }
}