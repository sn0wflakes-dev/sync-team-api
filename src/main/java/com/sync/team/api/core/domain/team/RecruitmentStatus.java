package com.sync.team.api.core.domain.team;

public enum RecruitmentStatus {
    RECRUITING("recruiting"),
    ONGOING("ongoing"), 
    CLOSED("closed");
    
    private final String value;
    
    RecruitmentStatus(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static RecruitmentStatus fromValue(String value) {
        for (RecruitmentStatus status : values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid recruitment status: " + value);
    }
}