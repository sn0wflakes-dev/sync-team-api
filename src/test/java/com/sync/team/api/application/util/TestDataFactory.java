package com.sync.team.api.application.util;

import com.sync.team.api.adapter.outbound.database.jpa.entity.UserEntity;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.*;

import java.time.OffsetDateTime;

public class TestDataFactory {
    public static UserRegisterCommand validCommand() {
        return new UserRegisterCommand(
                Username.of("testuser"),
                RawPassword.of("P@ssw0rdR00t1234"),
                Name.of("Abdurrahman", "Ali"),
                Email.of("test@mail.com")
        );
    }

    public static User validUser() {
        return User.reconstruct(
                SyncTeamId.of("test-id-123"),
                Name.of("Abdurrahman", "Ali"),
                Username.of("testuser"),
                Email.of("test@mail.com"),
                HashedPassword.of("hashed-password"),
                Timestamp.now()
        );
    }

    public static UserEntity validUserEntity() {
        UserEntity entity = new UserEntity();
        entity.setUserId("test-id-123");
        entity.setUsername("testuser");
        entity.setPassword("hashed-password");
        entity.setFirstName("Abdurrahman");
        entity.setLastName("Ali");
        entity.setEmail("test@mail.com");
        entity.setCreatedAt(OffsetDateTime.now());
        entity.setUpdatedAt(OffsetDateTime.now());
        return entity;
    }

}
