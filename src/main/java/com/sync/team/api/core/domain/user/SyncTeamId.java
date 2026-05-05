package com.sync.team.api.core.domain.user;

import java.util.UUID;

public class SyncTeamId {
    private final String value;

    private SyncTeamId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("User id can't be null or empty");
        }
        this.value = value;
    }

    public static SyncTeamId generateId() {
        return new SyncTeamId(UUID.randomUUID().toString());
    }

    public static SyncTeamId of(String value) {
        return new SyncTeamId(value);
    }

    public String getValue() {
        return value;
    }
}
