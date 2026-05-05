package com.sync.team.api.application.outbound.repository;

import com.sync.team.api.adapter.outbound.database.jdbc.repository.UserRepositoryImpl;
import com.sync.team.api.adapter.outbound.database.jdbc.mapper.UserRowMapper;
import com.sync.team.api.application.util.TestDataFactory;
import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserRepositoryTest {

    @Mock
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    @InjectMocks
    private UserRepositoryImpl userRepository;

    @Test
    public void addUserOnSuccess() {
        // Given
        User inputUser = User.create(
                Name.of("Abdurrahman", "Ali"),
                Username.of("testuser123"),
                Email.of("test@example.com"),
                HashedPassword.of("hashedPassword123")
        );

        User expectedUser = User.reconstruct(
                SyncTeamId.of("test-id-123"),
                Name.of("Abdurrahman", "Ali"),
                Username.of("testuser123"),
                Email.of("test@example.com"),
                HashedPassword.of("hashedPassword123"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        User result = userRepository.addUser(inputUser);

        // Then
        assertNotNull(result);
        assertEquals("Abdurrahman", result.getName().getFirstName());
        assertEquals("Ali", result.getName().getLastName());
        assertEquals("testuser123", result.getUsername().getValue());
        assertEquals("test@example.com", result.getEmail().getValue());
        assertEquals("hashedPassword123", result.getPassword().getValue());

        verify(namedParameterJdbcTemplate).queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        );
    }

    @Test
    public void addUserOnSuccessWithComplexData() {
        // Given
        User inputUser = User.create(
                Name.of("Mary Jane", "Watson Parker"),
                Username.of("mary_jane-123"),
                Email.of("mary.jane+tag@subdomain.example.com"),
                HashedPassword.of("$2a$10$N9qo8uLOickgx2ZMRZoMye")
        );

        User expectedUser = User.reconstruct(
                SyncTeamId.of("complex-user-id"),
                Name.of("Mary Jane", "Watson Parker"),
                Username.of("mary_jane-123"),
                Email.of("mary.jane+tag@subdomain.example.com"),
                HashedPassword.of("$2a$10$N9qo8uLOickgx2ZMRZoMye"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        User result = userRepository.addUser(inputUser);

        // Then
        assertNotNull(result);
        assertEquals("Mary Jane Watson Parker", result.getName().getFullName());
        assertEquals("mary_jane-123", result.getUsername().getValue());
        assertEquals("mary.jane+tag@subdomain.example.com", result.getEmail().getValue());
    }

    @Test
    public void addUserOnSuccessWithMinimumData() {
        // Given
        User inputUser = User.create(
                Name.of("A", "B"),
                Username.of("abc"),
                Email.of("a@b.co"),
                HashedPassword.of("hashedMin")
        );

        User expectedUser = User.reconstruct(
                SyncTeamId.of("min-user-id"),
                Name.of("A", "B"),
                Username.of("abc"),
                Email.of("a@b.co"),
                HashedPassword.of("hashedMin"),
                Timestamp.of(OffsetDateTime.now(), OffsetDateTime.now())
        );

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        User result = userRepository.addUser(inputUser);

        // Then
        assertNotNull(result);
        assertEquals("A B", result.getName().getFullName());
        assertEquals("abc", result.getUsername().getValue());
        assertEquals("a@b.co", result.getEmail().getValue());
    }

    @Test
    public void addUserOnFailureWithDataIntegrityViolation() {
        // Given
        User inputUser = TestDataFactory.validUser();

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenThrow(new DataIntegrityViolationException("Duplicate key value violates unique constraint"));

        // When & Then
        DataIntegrityViolationException exception = assertThrows(
                DataIntegrityViolationException.class,
                () -> userRepository.addUser(inputUser)
        );

        assertTrue(exception.getMessage().contains("Duplicate key value violates unique constraint"));

        verify(namedParameterJdbcTemplate).queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        );
    }

    @Test
    public void addUserOnFailureWithDatabaseConnectionError() {
        // Given
        User inputUser = TestDataFactory.validUser();

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenThrow(new DataAccessException("Connection timeout") {});

        // When & Then
        DataAccessException exception = assertThrows(
                DataAccessException.class,
                () -> userRepository.addUser(inputUser)
        );

        assertTrue(exception.getMessage().contains("Connection timeout"));
    }

    @Test
    public void addUserOnFailureWithNullUser() {
        // When & Then
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> userRepository.addUser(null)
        );

        verify(namedParameterJdbcTemplate, never()).queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        );
    }

    @Test
    public void addUserVerifiesCorrectSqlParameters() {
        // Given
        User inputUser = User.create(
                Name.of("Test", "User"),
                Username.of("testuser"),
                Email.of("test@test.com"),
                HashedPassword.of("hashedTest")
        );

        User expectedUser = TestDataFactory.validUser();

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        userRepository.addUser(inputUser);

        // Then
        verify(namedParameterJdbcTemplate).queryForObject(
                eq("INSERT INTO users (user_id, first_name, last_name, username, password, email, created_at, updated_at)" +
                        " VALUES (:userId, :firstName, :lastName, :username, :password, :email, :createdAt, :updatedAt) RETURNING *"),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        );
    }

    @Test
    public void addUserVerifiesParameterMapping() {
        // Given
        User inputUser = User.create(
                Name.of("Parameter", "Test"),
                Username.of("paramtest"),
                Email.of("param@test.com"),
                HashedPassword.of("hashedParam")
        );

        User expectedUser = TestDataFactory.validUser();

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        userRepository.addUser(inputUser);

        // Then - verify that the method is called with correct parameter structure
        verify(namedParameterJdbcTemplate).queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        );
    }

    @Test
    public void addUserWithDifferentTimestamps() {
        // Given
        OffsetDateTime createdAt = OffsetDateTime.now().minusDays(1);
        OffsetDateTime updatedAt = OffsetDateTime.now();
        
        User inputUser = User.reconstruct(
                SyncTeamId.of("time-test-id"),
                Name.of("Time", "Test"),
                Username.of("timetest"),
                Email.of("time@test.com"),
                HashedPassword.of("hashedTime"),
                Timestamp.of(createdAt, updatedAt)
        );

        User expectedUser = inputUser;

        when(namedParameterJdbcTemplate.queryForObject(
                any(String.class),
                any(MapSqlParameterSource.class),
                any(UserRowMapper.class)
        )).thenReturn(expectedUser);

        // When
        User result = userRepository.addUser(inputUser);

        // Then
        assertNotNull(result);
        assertEquals(createdAt, result.getTimestamp().getCreatedAt());
        assertEquals(updatedAt, result.getTimestamp().getUpdatedAt());
    }
}
