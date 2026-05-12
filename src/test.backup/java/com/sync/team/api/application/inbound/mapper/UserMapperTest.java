package com.sync.team.api.application.inbound.mapper;

import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.*;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class UserMapperTest {

    @Test
    public void registerCommandToDomain_Success() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("testuser"),
                RawPassword.of("TestPassword123!"),
                Name.of("John", "Doe"),
                Email.of("john@example.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("$2a$10$hashedPassword");

        // When
        User user = UserMapper.registerCommandToDomain(command, hashedPassword);

        // Then
        assertNotNull(user);
        assertEquals("testuser", user.getUsername().getValue());
        assertEquals("John Doe", user.getName().getFullName());
        assertEquals("John", user.getName().getFirstName());
        assertEquals("Doe", user.getName().getLastName());
        assertEquals("john@example.com", user.getEmail().getValue());
        assertEquals("$2a$10$hashedPassword", user.getPassword().getValue());
        assertNotNull(user.getId());
        assertNotNull(user.getTimestamp());
        assertNotNull(user.getTimestamp().getCreatedAt());
        assertNotNull(user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void registerCommandToDomain_SuccessWithComplexData() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("complex_user-123"),
                RawPassword.of("ComplexPassword123!@#"),
                Name.of("Mary Jane", "Watson Parker"),
                Email.of("mary.jane+tag@subdomain.example.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("$2b$12$complexHashedPassword");

        // When
        User user = UserMapper.registerCommandToDomain(command, hashedPassword);

        // Then
        assertNotNull(user);
        assertEquals("complex_user-123", user.getUsername().getValue());
        assertEquals("Mary Jane Watson Parker", user.getName().getFullName());
        assertEquals("mary.jane+tag@subdomain.example.com", user.getEmail().getValue());
        assertEquals("$2b$12$complexHashedPassword", user.getPassword().getValue());
    }

    @Test
    public void registerCommandToDomain_SuccessWithMinimumData() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("abc"),
                RawPassword.of("MinimumPassword123!"),
                Name.of("A", "B"),
                Email.of("a@b.co")
        );
        HashedPassword hashedPassword = HashedPassword.of("minHash");

        // When
        User user = UserMapper.registerCommandToDomain(command, hashedPassword);

        // Then
        assertNotNull(user);
        assertEquals("abc", user.getUsername().getValue());
        assertEquals("A B", user.getName().getFullName());
        assertEquals("a@b.co", user.getEmail().getValue());
        assertEquals("minHash", user.getPassword().getValue());
    }

    @Test
    public void registerCommandToDomain_GeneratesUniqueIds() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("uniquetest"),
                RawPassword.of("UniqueTestPassword123!"),
                Name.of("Unique", "Test"),
                Email.of("unique@test.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("uniqueHash");

        // When
        User user1 = UserMapper.registerCommandToDomain(command, hashedPassword);
        User user2 = UserMapper.registerCommandToDomain(command, hashedPassword);

        // Then
        assertNotEquals(user1.getId().getValue(), user2.getId().getValue());
    }

    @Test
    public void registerCommandToDomain_GeneratesCurrentTimestamp() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("timetest"),
                RawPassword.of("TimeTestPassword123!"),
                Name.of("Time", "Test"),
                Email.of("time@test.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("timeHash");

        OffsetDateTime before = OffsetDateTime.now();

        // When
        User user = UserMapper.registerCommandToDomain(command, hashedPassword);

        OffsetDateTime after = OffsetDateTime.now();

        // Then
        assertFalse(user.getTimestamp().getCreatedAt().isBefore(before));
        assertFalse(user.getTimestamp().getCreatedAt().isAfter(after));
        assertEquals(user.getTimestamp().getCreatedAt(), user.getTimestamp().getUpdatedAt());
    }

    @Test
    public void userDomainToRegisterQuery_Success() {
        // Given
        User user = User.reconstruct(
                SyncTeamId.of("test-id-123"),
                Name.of("Query", "Test"),
                Username.of("querytest"),
                Email.of("query@test.com"),
                HashedPassword.of("queryHash"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        // When
        UserRegisterQuery query = UserMapper.userDomainToRegisterQuery(user);

        // Then
        assertNotNull(query);
        assertEquals("querytest", query.username().getValue());
        assertEquals("Query Test", query.name().getFullName());
        assertEquals("Query", query.name().getFirstName());
        assertEquals("Test", query.name().getLastName());
    }

    @Test
    public void userDomainToRegisterQuery_SuccessWithComplexName() {
        // Given
        User user = User.reconstruct(
                SyncTeamId.of("complex-query-id"),
                Name.of("Elizabeth Mary", "Johnson Smith"),
                Username.of("elizabeth_johnson"),
                Email.of("elizabeth@example.com"),
                HashedPassword.of("elizabethHash"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        // When
        UserRegisterQuery query = UserMapper.userDomainToRegisterQuery(user);

        // Then
        assertNotNull(query);
        assertEquals("elizabeth_johnson", query.username().getValue());
        assertEquals("Elizabeth Mary Johnson Smith", query.name().getFullName());
        assertEquals("Elizabeth Mary", query.name().getFirstName());
        assertEquals("Johnson Smith", query.name().getLastName());
    }

    @Test
    public void userDomainToRegisterQuery_SuccessWithMinimumData() {
        // Given
        User user = User.reconstruct(
                SyncTeamId.of("min-query-id"),
                Name.of("X", "Y"),
                Username.of("xyz"),
                Email.of("x@y.co"),
                HashedPassword.of("xyHash"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        // When
        UserRegisterQuery query = UserMapper.userDomainToRegisterQuery(user);

        // Then
        assertNotNull(query);
        assertEquals("xyz", query.username().getValue());
        assertEquals("X Y", query.name().getFullName());
    }

    @Test
    public void userDomainToRegisterQuery_PreservesOriginalValues() {
        // Given
        Name originalName = Name.of("Preserve", "Test");
        Username originalUsername = Username.of("preservetest");
        User user = User.reconstruct(
                SyncTeamId.of("preserve-id"),
                originalName,
                originalUsername,
                Email.of("preserve@test.com"),
                HashedPassword.of("preserveHash"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        // When
        UserRegisterQuery query = UserMapper.userDomainToRegisterQuery(user);

        // Then
        assertSame(originalUsername, query.username());
        assertSame(originalName, query.name());
    }

    @Test
    public void fullMappingRoundTrip_Success() {
        // Given - Start with command
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("roundtrip"),
                RawPassword.of("RoundTripPassword123!"),
                Name.of("Round", "Trip"),
                Email.of("roundtrip@test.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("roundTripHash");

        // When - Map command to domain, then domain to query
        User user = UserMapper.registerCommandToDomain(command, hashedPassword);
        UserRegisterQuery query = UserMapper.userDomainToRegisterQuery(user);

        // Then - Verify consistency
        assertEquals(command.username().getValue(), query.username().getValue());
        assertEquals(command.name().getFullName(), query.name().getFullName());
        assertEquals(command.name().getFirstName(), query.name().getFirstName());
        assertEquals(command.name().getLastName(), query.name().getLastName());
        
        // Email is not included in query, but verify user has correct email
        assertEquals(command.email().getValue(), user.getEmail().getValue());
        assertEquals(hashedPassword.getValue(), user.getPassword().getValue());
    }

    @Test
    public void userMapperIsStateless() {
        // Given
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("stateless"),
                RawPassword.of("StatelessPassword123!"),
                Name.of("Stateless", "Test"),
                Email.of("stateless@test.com")
        );
        HashedPassword hashedPassword = HashedPassword.of("statelessHash");

        // When - Multiple calls should not affect each other
        User user1 = UserMapper.registerCommandToDomain(command, hashedPassword);
        User user2 = UserMapper.registerCommandToDomain(command, hashedPassword);

        UserRegisterQuery query1 = UserMapper.userDomainToRegisterQuery(user1);
        UserRegisterQuery query2 = UserMapper.userDomainToRegisterQuery(user2);

        // Then - Results should be independent
        assertNotSame(user1, user2);
        assertNotSame(query1, query2);
        assertNotEquals(user1.getId().getValue(), user2.getId().getValue());
        assertEquals(query1.username().getValue(), query2.username().getValue());
        assertEquals(query1.name().getFullName(), query2.name().getFullName());
    }
}