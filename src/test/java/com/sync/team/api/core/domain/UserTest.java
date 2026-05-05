package com.sync.team.api.core.domain;

import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class UserTest {

    @Test
    public void userCreateOnSuccess() {
        Name name = Name.of("John", "Doe");
        Username username = Username.of("johndoe");
        Email email = Email.of("john.doe@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user = User.create(name, username, email, hashedPassword);

        Assertions.assertNotNull(user.getId());
        Assertions.assertEquals(name, user.getName());
        Assertions.assertEquals(username, user.getUsername());
        Assertions.assertEquals(email, user.getEmail());
        Assertions.assertEquals(hashedPassword, user.getPassword());
        Assertions.assertNotNull(user.getTimestamp());
        Assertions.assertNotNull(user.getTimestamp().getCreatedAt());
        Assertions.assertNotNull(user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userCreateGeneratesUniqueIds() {
        Name name = Name.of("Jane", "Smith");
        Username username = Username.of("janesmith");
        Email email = Email.of("jane.smith@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user1 = User.create(name, username, email, hashedPassword);
        User user2 = User.create(name, username, email, hashedPassword);

        Assertions.assertNotEquals(user1.getId().getValue(), user2.getId().getValue());
    }

    @Test
    public void userCreateSetsCurrentTimestamp() {
        Name name = Name.of("Alice", "Johnson");
        Username username = Username.of("alicejohnson");
        Email email = Email.of("alice@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        OffsetDateTime before = OffsetDateTime.now();
        User user = User.create(name, username, email, hashedPassword);
        OffsetDateTime after = OffsetDateTime.now();

        Assertions.assertFalse(user.getTimestamp().getCreatedAt().isBefore(before));
        Assertions.assertFalse(user.getTimestamp().getCreatedAt().isAfter(after));
        Assertions.assertEquals(user.getTimestamp().getCreatedAt(), user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userReconstructOnSuccess() {
        SyncTeamId id = SyncTeamId.of("12345678-1234-1234-1234-123456789abc");
        Name name = Name.of("Bob", "Wilson");
        Username username = Username.of("bobwilson");
        Email email = Email.of("bob@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");
        OffsetDateTime createdAt = OffsetDateTime.of(2023, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime updatedAt = OffsetDateTime.of(2023, 1, 2, 15, 30, 0, 0, ZoneOffset.UTC);
        Timestamp timestamp = Timestamp.of(createdAt, updatedAt);

        User user = User.reconstruct(id, name, username, email, hashedPassword, timestamp);

        Assertions.assertEquals(id, user.getId());
        Assertions.assertEquals(name, user.getName());
        Assertions.assertEquals(username, user.getUsername());
        Assertions.assertEquals(email, user.getEmail());
        Assertions.assertEquals(hashedPassword, user.getPassword());
        Assertions.assertEquals(timestamp, user.getTimestamp());
        Assertions.assertEquals(createdAt, user.getTimestamp().getCreatedAt());
        Assertions.assertEquals(updatedAt, user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userReconstructWithSameTimestamps() {
        SyncTeamId id = SyncTeamId.of("test-user-id");
        Name name = Name.of("Charlie", "Brown");
        Username username = Username.of("charliebrown");
        Email email = Email.of("charlie@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");
        OffsetDateTime sameTime = OffsetDateTime.of(2023, 6, 15, 12, 0, 0, 0, ZoneOffset.UTC);
        Timestamp timestamp = Timestamp.of(sameTime, sameTime);

        User user = User.reconstruct(id, name, username, email, hashedPassword, timestamp);

        Assertions.assertEquals(id, user.getId());
        Assertions.assertEquals(timestamp, user.getTimestamp());
        Assertions.assertEquals(sameTime, user.getTimestamp().getCreatedAt());
        Assertions.assertEquals(sameTime, user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userReconstructWithNullTimestamps() {
        SyncTeamId id = SyncTeamId.of("test-user-id-2");
        Name name = Name.of("Diana", "Prince");
        Username username = Username.of("dianaprince");
        Email email = Email.of("diana@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");
        Timestamp timestamp = Timestamp.of(null, null);

        User user = User.reconstruct(id, name, username, email, hashedPassword, timestamp);

        Assertions.assertEquals(id, user.getId());
        Assertions.assertEquals(timestamp, user.getTimestamp());
        Assertions.assertNull(user.getTimestamp().getCreatedAt());
        Assertions.assertNull(user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userGettersReturnCorrectValues() {
        SyncTeamId id = SyncTeamId.of("user-id-123");
        Name name = Name.of("Edward", "Norton");
        Username username = Username.of("ednorton");
        Email email = Email.of("ed.norton@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");
        Timestamp timestamp = Timestamp.now();

        User user = User.reconstruct(id, name, username, email, hashedPassword, timestamp);

        Assertions.assertSame(id, user.getId());
        Assertions.assertSame(name, user.getName());
        Assertions.assertSame(username, user.getUsername());
        Assertions.assertSame(email, user.getEmail());
        Assertions.assertSame(hashedPassword, user.getPassword());
        Assertions.assertSame(timestamp, user.getTimestamp());
    }

    @Test
    public void userCreateWithComplexName() {
        Name name = Name.of("Mary Jane", "Watson Parker");
        Username username = Username.of("mjwatsonparker");
        Email email = Email.of("mary.jane@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user = User.create(name, username, email, hashedPassword);

        Assertions.assertEquals("Mary Jane Watson Parker", user.getName().getFullName());
        Assertions.assertEquals("Mary Jane", user.getName().getFirstName());
        Assertions.assertEquals("Watson Parker", user.getName().getLastName());
    }

    @Test
    public void userCreateWithUsernameContainingHyphensAndUnderscores() {
        Name name = Name.of("Test", "User");
        Username username = Username.of("test_user-name_123");
        Email email = Email.of("test@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user = User.create(name, username, email, hashedPassword);

        Assertions.assertEquals("test_user-name_123", user.getUsername().getValue());
    }

    @Test
    public void userCreateWithComplexEmail() {
        Name name = Name.of("Test", "User");
        Username username = Username.of("testuser");
        Email email = Email.of("test.user+tag@subdomain.example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user = User.create(name, username, email, hashedPassword);

        Assertions.assertEquals("test.user+tag@subdomain.example.com", user.getEmail().getValue());
    }

    @Test
    public void userCreateWithDifferentHashedPasswordFormats() {
        Name name = Name.of("Test", "User");
        Username username = Username.of("testuser");
        Email email = Email.of("test@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj5kC5.LR5q6");

        User user = User.create(name, username, email, hashedPassword);

        Assertions.assertEquals("$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBPj5kC5.LR5q6", user.getPassword().getValue());
    }

    @Test
    public void userImmutableAfterCreation() {
        Name name = Name.of("Immutable", "User");
        Username username = Username.of("immutableuser");
        Email email = Email.of("immutable@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPasswordValue");

        User user = User.create(name, username, email, hashedPassword);
        
        SyncTeamId originalId = user.getId();
        Name originalName = user.getName();
        Username originalUsername = user.getUsername();
        Email originalEmail = user.getEmail();
        Password originalPassword = user.getPassword();
        Timestamp originalTimestamp = user.getTimestamp();

        Assertions.assertSame(originalId, user.getId());
        Assertions.assertSame(originalName, user.getName());
        Assertions.assertSame(originalUsername, user.getUsername());
        Assertions.assertSame(originalEmail, user.getEmail());
        Assertions.assertSame(originalPassword, user.getPassword());
        Assertions.assertSame(originalTimestamp, user.getTimestamp());
    }

    @Test
    public void userReconstructPreservesAllInputs() {
        SyncTeamId id = SyncTeamId.of("preserve-test-id");
        Name name = Name.of("Preserve", "Test");
        Username username = Username.of("preservetest");
        Email email = Email.of("preserve@example.com");
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$preservedHash");
        Timestamp timestamp = Timestamp.of(
                OffsetDateTime.of(2023, 3, 1, 8, 0, 0, 0, ZoneOffset.UTC),
                OffsetDateTime.of(2023, 3, 15, 16, 30, 0, 0, ZoneOffset.UTC)
        );

        User user = User.reconstruct(id, name, username, email, hashedPassword, timestamp);

        Assertions.assertSame(id, user.getId());
        Assertions.assertSame(name, user.getName());
        Assertions.assertSame(username, user.getUsername());
        Assertions.assertSame(email, user.getEmail());
        Assertions.assertSame(hashedPassword, user.getPassword());
        Assertions.assertSame(timestamp, user.getTimestamp());
    }
}