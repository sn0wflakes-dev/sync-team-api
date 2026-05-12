package com.sync.team.api.core.domain.user;

import com.sync.team.api.core.domain.shared.Timestamp;

import java.time.OffsetDateTime;

public class User {
    private final SyncTeamId id;
    private final Name name;
    private final Username username;
    private final Email email;
    private final Password password;
    private final Timestamp timestamp;

    public static User create(
            Name name,
            Username username,
            Email email,
            Password hashPassword
    ) {
        return new User(
                SyncTeamId.generateId(),
                name,
                username,
                email,
                hashPassword,
                Timestamp.now()
        );
    }

    public static User reconstruct(
            SyncTeamId id,
            Name name,
            Username username,
            Email email,
            Password hashPassword,
            Timestamp timestamp
    ) {
        return new User(
                id,
                name,
                username,
                email,
                hashPassword,
                timestamp
        );
    }

    private User(
            SyncTeamId id,
            Name name,
            Username username,
            Email email,
            Password password,
            Timestamp timestamp) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
        this.timestamp = timestamp;
    }

    public SyncTeamId getId() {
        return id;
    }

    public Name getName() {
        return name;
    }

    public Username getUsername() {
        return username;
    }

    public Email getEmail() {
        return email;
    }

    public Password getPassword() {
        return password;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }
}
