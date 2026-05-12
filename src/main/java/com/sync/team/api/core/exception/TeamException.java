package com.sync.team.api.core.exception;

public class TeamException extends DomainException {
    
    public TeamException(String message) {
        super("TEAM_ERROR", message);
    }
}