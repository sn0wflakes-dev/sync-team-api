package com.sync.team.api.adapter.inbound.rest.mapper;

import com.sync.team.api.adapter.inbound.rest.model.request.UserRegisterRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.UserRegisterResponse;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.RawPassword;
import com.sync.team.api.core.domain.user.Username;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class UserRestMapperTest {

    @Test
    public void requestToCommand_Success() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "testuser",
                "TestPassword123!",
                "John",
                "Doe",
                "john@example.com"
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then
        assertNotNull(command);
        assertEquals("testuser", command.username().getValue());
        assertEquals("TestPassword123!", command.password().getValue());
        assertEquals("John Doe", command.name().getFullName());
        assertEquals("John", command.name().getFirstName());
        assertEquals("Doe", command.name().getLastName());
        assertEquals("john@example.com", command.email().getValue());
    }

    @Test
    public void requestToCommand_SuccessWithComplexData() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "complex_user-123",
                "ComplexPassword123!@#$%",
                "Mary Jane",
                "Watson Parker",
                "mary.jane+tag@subdomain.example.com"
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then
        assertNotNull(command);
        assertEquals("complex_user-123", command.username().getValue());
        assertEquals("ComplexPassword123!@#$%", command.password().getValue());
        assertEquals("Mary Jane Watson Parker", command.name().getFullName());
        assertEquals("Mary Jane", command.name().getFirstName());
        assertEquals("Watson Parker", command.name().getLastName());
        assertEquals("mary.jane+tag@subdomain.example.com", command.email().getValue());
    }

    @Test
    public void requestToCommand_SuccessWithMinimumData() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "abc",
                "MinimumPassword123!",
                "A",
                "B",
                "a@b.co"
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then
        assertNotNull(command);
        assertEquals("abc", command.username().getValue());
        assertEquals("MinimumPassword123!", command.password().getValue());
        assertEquals("A B", command.name().getFullName());
        assertEquals("a@b.co", command.email().getValue());
    }

    @Test
    public void requestToCommand_SuccessWithSpecialCharacters() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "user_with-special123",
                "SpecialChars!@#$%^&*()123",
                "José María",
                "García López",
                "jose.maria@test-domain.co.uk"
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then
        assertNotNull(command);
        assertEquals("user_with-special123", command.username().getValue());
        assertEquals("SpecialChars!@#$%^&*()123", command.password().getValue());
        assertEquals("José María García López", command.name().getFullName());
        assertEquals("José María", command.name().getFirstName());
        assertEquals("García López", command.name().getLastName());
        assertEquals("jose.maria@test-domain.co.uk", command.email().getValue());
    }

    @Test
    public void requestToCommand_SuccessWithWhitespace() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "  trimtest  ",
                "  TrimTestPassword123!  ",
                "  Trim  ",
                "  Test  ",
                "  trim@test.com  "
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then
        assertNotNull(command);
        assertEquals("trimtest", command.username().getValue());
        assertEquals("TrimTestPassword123!", command.password().getValue());
        assertEquals("Trim Test", command.name().getFullName());
        assertEquals("Trim", command.name().getFirstName());
        assertEquals("Test", command.name().getLastName());
        assertEquals("trim@test.com", command.email().getValue());
    }

    @Test
    public void requestToCommand_ThrowsExceptionWithInvalidUsername() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "ab",  // Too short
                "ValidPassword123!",
                "Valid",
                "Name",
                "valid@email.com"
        );

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            UserRestMapper.requestToCommand(request);
        });

        assertTrue(exception.getMessage().contains("Username must be between"));
    }

    @Test
    public void requestToCommand_ThrowsExceptionWithInvalidPassword() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "validuser",
                "short",  // Too short
                "Valid",
                "Name",
                "valid@email.com"
        );

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            UserRestMapper.requestToCommand(request);
        });

        assertTrue(exception.getMessage().contains("Password must be between"));
    }

    @Test
    public void requestToCommand_ThrowsExceptionWithInvalidEmail() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "validuser",
                "ValidPassword123!",
                "Valid",
                "Name",
                "invalid-email"  // Invalid format
        );

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            UserRestMapper.requestToCommand(request);
        });

        assertTrue(exception.getMessage().contains("Invalid email format"));
    }

    @Test
    public void requestToCommand_ThrowsExceptionWithInvalidName() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "validuser",
                "ValidPassword123!",
                "",  // Empty first name
                "Name",
                "valid@email.com"
        );

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            UserRestMapper.requestToCommand(request);
        });

        assertTrue(exception.getMessage().contains("First name can't be null or empty"));
    }

    @Test
    public void queryToResponse_Success() {
        // Given
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("responsetest"),
                Name.of("Response", "Test")
        );

        // When
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then
        assertNotNull(response);
        assertEquals("responsetest", response.username());
        assertEquals("Response Test", response.name());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    public void queryToResponse_SuccessWithComplexData() {
        // Given
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("complex_response-123"),
                Name.of("Complex Response", "Test Case")
        );

        // When
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then
        assertNotNull(response);
        assertEquals("complex_response-123", response.username());
        assertEquals("Complex Response Test Case", response.name());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    public void queryToResponse_SuccessWithMinimumData() {
        // Given
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("abc"),
                Name.of("A", "B")
        );

        // When
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then
        assertNotNull(response);
        assertEquals("abc", response.username());
        assertEquals("A B", response.name());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    public void queryToResponse_SuccessWithSpecialCharactersInName() {
        // Given
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("special_chars"),
                Name.of("José María", "García López")
        );

        // When
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then
        assertNotNull(response);
        assertEquals("special_chars", response.username());
        assertEquals("José María García López", response.name());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    public void queryToResponse_AlwaysIncludesSuccessMessage() {
        // Given
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("messagetest"),
                Name.of("Message", "Test")
        );

        // When
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then
        assertNotNull(response.message());
        assertEquals("User registered successfully", response.message());
        assertFalse(response.message().isEmpty());
    }

    @Test
    public void fullMappingRoundTrip_Success() {
        // Given - Start with request
        UserRegisterRequest request = new UserRegisterRequest(
                "roundtrip",
                "RoundTripPassword123!",
                "Round",
                "Trip",
                "roundtrip@test.com"
        );

        // When - Map request to command, create query, then map to response
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);
        UserRegisterQuery query = new UserRegisterQuery(
                command.username(),
                command.name()
        );
        UserRegisterResponse response = UserRestMapper.queryToResponse(query);

        // Then - Verify consistency
        assertEquals(request.username(), response.username());
        assertEquals(request.firstName() + " " + request.lastName(), response.name());
        assertEquals("User registered successfully", response.message());
    }

    @Test
    public void mappersAreStateless() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "stateless",
                "StatelessPassword123!",
                "Stateless",
                "Test",
                "stateless@test.com"
        );
        UserRegisterQuery query = new UserRegisterQuery(
                Username.of("stateless"),
                Name.of("Stateless", "Test")
        );

        // When - Multiple calls should not affect each other
        UserRegisterCommand command1 = UserRestMapper.requestToCommand(request);
        UserRegisterCommand command2 = UserRestMapper.requestToCommand(request);

        UserRegisterResponse response1 = UserRestMapper.queryToResponse(query);
        UserRegisterResponse response2 = UserRestMapper.queryToResponse(query);

        // Then - Results should be independent but equivalent
        assertNotSame(command1, command2);
        assertNotSame(response1, response2);

        assertEquals(command1.username().getValue(), command2.username().getValue());
        assertEquals(command1.name().getFullName(), command2.name().getFullName());
        assertEquals(command1.email().getValue(), command2.email().getValue());
        assertEquals(command1.password().getValue(), command2.password().getValue());

        assertEquals(response1.username(), response2.username());
        assertEquals(response1.name(), response2.name());
        assertEquals(response1.message(), response2.message());
    }

    @Test
    public void requestToCommand_PreservesDataTypes() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "datatypes",
                "DataTypesPassword123!",
                "Data",
                "Types",
                "datatypes@test.com"
        );

        // When
        UserRegisterCommand command = UserRestMapper.requestToCommand(request);

        // Then - Verify proper domain object creation
        assertInstanceOf(Username.class, command.username());
        assertInstanceOf(Name.class, command.name());
        assertInstanceOf(Email.class, command.email());
        assertInstanceOf(RawPassword.class, command.password());
    }
}