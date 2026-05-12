package com.sync.team.api.application.service;

import com.sync.team.api.adapter.outbound.database.jpa.entity.UserEntity;
import com.sync.team.api.adapter.outbound.database.jpa.repository.UserJpaRepository;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.application.outbound.event.DomainEventPublisher;
import com.sync.team.api.application.outbound.repository.UserRepository;
import com.sync.team.api.application.util.TestDataFactory;
import com.sync.team.api.core.domain.event.UserRegisteredEvent;
import com.sync.team.api.core.domain.user.*;
import com.sync.team.api.core.exception.user.EmailAlreadyExist;
import com.sync.team.api.core.exception.user.UsernameAlreadyExist;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserJpaRepository userJpaRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private UserService userService;

    @Test
    void should_register_user_successfully() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        User savedUser = TestDataFactory.validUser();

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        UserRegisterQuery result = userService.registerUser(command);

        // Assert
        assertNotNull(result);
        assertNotNull(result.id());
        assertEquals(command.username().getValue(), result.username().getValue());
        assertEquals(command.name().getFirstName(), result.name().getFirstName());
        assertEquals(command.name().getLastName(), result.name().getLastName());
        assertEquals(command.email().getValue(), result.email().getValue());

        verify(passwordEncoder).encode(command.password().getValue());
        verify(userRepository).addUser(any(User.class));
        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository).findByEmail(command.email().getValue());
        verify(eventPublisher).publish(any(UserRegisteredEvent.class));
    }

    @Test
    void should_register_user_successfully_with_complex_data() {
        // Arrange
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("complex_user-123"),
                RawPassword.of("ComplexP@ssw0rd1234!"),
                Name.of("Mary Jane", "Watson Parker"),
                Email.of("mary.jane+tag@subdomain.example.com")
        );

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("$2a$10$hashedComplexPassword");

        User savedUser = User.create(
                Name.of("Mary Jane", "Watson Parker"),
                Username.of("complex_user-123"),
                Email.of("mary.jane+tag@subdomain.example.com"),
                HashedPassword.of("$2a$10$hashedComplexPassword")
        );

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        UserRegisterQuery result = userService.registerUser(command);

        // Assert
        assertNotNull(result);
        assertEquals("complex_user-123", result.username().getValue());
        assertEquals("Mary Jane Watson Parker", result.name().getFullName());
    }

    @Test
    void should_register_user_successfully_with_minimum_data() {
        // Arrange
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("abc"),
                RawPassword.of("MinimumP@ssw0rd123"),
                Name.of("A", "B"),
                Email.of("a@b.co")
        );

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashedMin");

        User savedUser = User.create(
                Name.of("A", "B"),
                Username.of("abc"),
                Email.of("a@b.co"),
                HashedPassword.of("hashedMin")
        );

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        UserRegisterQuery result = userService.registerUser(command);

        // Assert
        assertNotNull(result);
        assertEquals("abc", result.username().getValue());
        assertEquals("A B", result.name().getFullName());
    }

    @Test
    void should_throw_exception_when_username_already_exists() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(command.username().getValue()))
                .thenReturn(Optional.of(TestDataFactory.validUserEntity()));

        // Act & Assert
        UsernameAlreadyExist exception = assertThrows(UsernameAlreadyExist.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("used"));
        assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());

        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).addUser(any(User.class));
    }

    @Test
    void should_throw_exception_when_email_already_exists() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(command.username().getValue()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(command.email().getValue()))
                .thenReturn(Optional.of(TestDataFactory.validUserEntity()));

        // Act & Assert
        EmailAlreadyExist exception = assertThrows(EmailAlreadyExist.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("used"));
        assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());

        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository).findByEmail(command.email().getValue());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).addUser(any(User.class));
    }

    @Test
    void should_handle_repository_exception_during_registration() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        when(userRepository.addUser(any(User.class)))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userService.registerUser(command)
        );

        assertEquals("Database connection failed", exception.getMessage());

        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository).findByEmail(command.email().getValue());
        verify(passwordEncoder).encode(command.password().getValue());
        verify(userRepository).addUser(any(User.class));
    }

    @Test
    void should_handle_data_integrity_violation_during_registration() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        when(userRepository.addUser(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("Duplicate key value violates unique constraint"));

        // Act & Assert
        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("Duplicate key value violates unique constraint"));

        verify(userRepository).addUser(any(User.class));
    }

    @Test
    void should_handle_database_connection_error_during_username_check() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenThrow(new DataAccessException("Database connection timeout") {});

        // Act & Assert
        DataAccessException exception = assertThrows(DataAccessException.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("Database connection timeout"));

        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository, never()).findByEmail(anyString());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).addUser(any(User.class));
    }

    @Test
    void should_handle_database_connection_error_during_email_check() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenThrow(new DataAccessException("Database connection timeout") {});

        // Act & Assert
        DataAccessException exception = assertThrows(DataAccessException.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("Database connection timeout"));

        verify(userJpaRepository).findByUsername(command.username().getValue());
        verify(userJpaRepository).findByEmail(command.email().getValue());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).addUser(any(User.class));
    }

    @Test
    void should_handle_password_encoder_failure() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenThrow(new RuntimeException("Password encoding failed"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userService.registerUser(command)
        );

        assertEquals("Password encoding failed", exception.getMessage());

        verify(passwordEncoder).encode(command.password().getValue());
        verify(userRepository, never()).addUser(any(User.class));
    }

    @Test
    void should_verify_password_encoding_with_correct_raw_password() {
        // Arrange
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("encodingtest"),
                RawPassword.of("TestEncoding123!@#"),
                Name.of("Encoding", "Test"),
                Email.of("encoding@test.com")
        );

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(eq("TestEncoding123!@#")))
                .thenReturn("$2a$10$encodedPasswordHash");

        User savedUser = TestDataFactory.validUser();

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        userService.registerUser(command);

        // Assert
        verify(passwordEncoder).encode("TestEncoding123!@#");
        verify(userRepository).addUser(argThat(user -> 
                user.getPassword().getValue().equals("$2a$10$encodedPasswordHash")
        ));
    }

    @Test
    void should_create_user_with_correct_domain_objects() {
        // Arrange
        UserRegisterCommand command = new UserRegisterCommand(
                Username.of("domaintest"),
                RawPassword.of("DomainTest123!@#"),
                Name.of("Domain", "Test"),
                Email.of("domain@test.com")
        );

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashedDomain");

        User savedUser = TestDataFactory.validUser();

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        userService.registerUser(command);

        // Assert
        verify(userRepository).addUser(argThat(user -> {
            return user.getUsername().getValue().equals("domaintest") &&
                   user.getName().getFirstName().equals("Domain") &&
                   user.getName().getLastName().equals("Test") &&
                   user.getEmail().getValue().equals("domain@test.com") &&
                   user.getPassword().getValue().equals("hashedDomain") &&
                   user.getId() != null &&
                   user.getTimestamp() != null;
        }));
    }

    @Test
    void should_handle_concurrent_registration_attempts() {
        // Arrange - Simulate race condition where user is created between checks
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(TestDataFactory.validUserEntity()));

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        when(userRepository.addUser(any(User.class)))
                .thenThrow(new DataIntegrityViolationException("Unique constraint violation"));

        // Act & Assert
        DataIntegrityViolationException exception = assertThrows(DataIntegrityViolationException.class, () ->
                userService.registerUser(command)
        );

        assertTrue(exception.getMessage().contains("Unique constraint violation"));
    }

    @Test
    void should_verify_service_calls_in_correct_order() {
        // Arrange
        UserRegisterCommand command = TestDataFactory.validCommand();

        when(userJpaRepository.findByUsername(anyString()))
                .thenReturn(Optional.empty());

        when(userJpaRepository.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("hashed-password");

        User savedUser = TestDataFactory.validUser();

        when(userRepository.addUser(any(User.class)))
                .thenReturn(savedUser);

        // Act
        userService.registerUser(command);

        // Assert - Verify the order of operations
        var inOrder = inOrder(userJpaRepository, passwordEncoder, userRepository);
        inOrder.verify(userJpaRepository).findByUsername(command.username().getValue());
        inOrder.verify(userJpaRepository).findByEmail(command.email().getValue());
        inOrder.verify(passwordEncoder).encode(command.password().getValue());
        inOrder.verify(userRepository).addUser(any(User.class));
    }
}
