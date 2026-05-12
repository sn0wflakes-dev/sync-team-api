package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.UserRegisterRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.UserRegisterResponse;
import com.sync.team.api.application.inbound.UserUseCase;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.application.service.ValidationService;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.Username;
import com.sync.team.api.core.exception.user.EmailAlreadyExist;
import com.sync.team.api.core.exception.user.UsernameAlreadyExist;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private ValidationService validationService;

    @Mock
    private UserUseCase userUseCase;

    @Mock
    private HttpServletRequest httpServletRequest;

    @InjectMocks
    private UserController userController;

    @Test
    void registerUser_Success() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "testuser123",
                "TestPassword123!@#$",
                "John",
                "Doe",
                "john.doe@example.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("testuser123"),
                Name.of("John", "Doe")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getMetadata());
        assertNotNull(response.getBody().getData());
        assertEquals("testuser123", response.getBody().getData().username());
        assertEquals("John Doe", response.getBody().getData().name());
        assertEquals("User registered successfully", response.getBody().getData().message());
        assertEquals("/api/v1/users/register", response.getBody().getMetadata().getPath());
        assertNotNull(response.getBody().getMetadata().getRequestId());
        assertNotNull(response.getBody().getMetadata().getTimestamp());

        verify(validationService).validate(request);
        verify(userUseCase).registerUser(any(UserRegisterCommand.class));
    }

    @Test
    void registerUser_SuccessWithComplexData() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "complex_user-123",
                "ComplexPassword123!@#$%",
                "Mary Jane",
                "Watson Parker",
                "mary.jane+tag@subdomain.example.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("complex_user-123"),
                Name.of("Mary Jane", "Watson Parker")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("complex_user-123", response.getBody().getData().username());
        assertEquals("Mary Jane Watson Parker", response.getBody().getData().name());
    }

    @Test
    void registerUser_SuccessWithMinimumData() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "abc",
                "MinimumPassword123!",
                "A",
                "B",
                "a@b.co"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("abc"),
                Name.of("A", "B")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("abc", response.getBody().getData().username());
        assertEquals("A B", response.getBody().getData().name());
    }

    @Test
    void registerUser_VerifiesValidationServiceCall() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "validationtest",
                "ValidationTest12345!",
                "Validation",
                "Test",
                "validation@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("validationtest"),
                Name.of("Validation", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        userController.registerUser(request, httpServletRequest);

        // Then
        verify(validationService).validate(eq(request));
    }

    @Test
    void registerUser_VerifiesUseCaseCall() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "usecasetest",
                "UseCaseTestPassw0rd!",
                "UseCase",
                "Test",
                "usecase@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("usecasetest"),
                Name.of("UseCase", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        userController.registerUser(request, httpServletRequest);

        // Then
        verify(userUseCase).registerUser(argThat(command -> {
            return command.username().getValue().equals("usecasetest") &&
                   command.name().getFirstName().equals("UseCase") &&
                   command.name().getLastName().equals("Test") &&
                   command.email().getValue().equals("usecase@test.com") &&
                   command.password().getValue().equals("UseCaseTestPassw0rd!");
        }));
    }

    @Test
    void registerUser_HandlesValidationException() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "",
                "",
                "",
                "",
                ""
        );

        doThrow(new IllegalArgumentException("Validation failed"))
                .when(validationService).validate(request);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                userController.registerUser(request, httpServletRequest)
        );

        assertEquals("Validation failed", exception.getMessage());

        verify(validationService).validate(request);
        verify(userUseCase, never()).registerUser(any(UserRegisterCommand.class));
    }

    @Test
    void registerUser_HandlesUsernameAlreadyExistException() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "existinguser",
                "ExistingUserPassw0rd!",
                "Existing",
                "User",
                "existing@user.com"
        );

        when(userUseCase.registerUser(any(UserRegisterCommand.class)))
                .thenThrow(new UsernameAlreadyExist("existinguser"));

        // When & Then
        UsernameAlreadyExist exception = assertThrows(UsernameAlreadyExist.class, () ->
                userController.registerUser(request, httpServletRequest)
        );

        assertTrue(exception.getMessage().contains("existinguser"));
        assertEquals("USERNAME_ALREADY_EXIST", exception.getCode());

        verify(validationService).validate(request);
        verify(userUseCase).registerUser(any(UserRegisterCommand.class));
    }

    @Test
    void registerUser_HandlesEmailAlreadyExistException() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "newuser",
                "NewUserPassword123!",
                "New",
                "User",
                "existing@email.com"
        );

        when(userUseCase.registerUser(any(UserRegisterCommand.class)))
                .thenThrow(new EmailAlreadyExist("existing@email.com"));

        // When & Then
        EmailAlreadyExist exception = assertThrows(EmailAlreadyExist.class, () ->
                userController.registerUser(request, httpServletRequest)
        );

        assertTrue(exception.getMessage().contains("existing@email.com"));
        assertEquals("EMAIL_ALREADY_EXIST", exception.getCode());

        verify(validationService).validate(request);
        verify(userUseCase).registerUser(any(UserRegisterCommand.class));
    }

    @Test
    void registerUser_HandlesGenericRuntimeException() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "erroruser",
                "ErrorUserPassword123!",
                "Error",
                "User",
                "error@user.com"
        );

        when(userUseCase.registerUser(any(UserRegisterCommand.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                userController.registerUser(request, httpServletRequest)
        );

        assertEquals("Unexpected error", exception.getMessage());

        verify(validationService).validate(request);
        verify(userUseCase).registerUser(any(UserRegisterCommand.class));
    }

    @Test
    void registerUser_VerifiesWebResponseStructure() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "structuretest",
                "StructureTestPassw0rd!",
                "Structure",
                "Test",
                "structure@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("structuretest"),
                Name.of("Structure", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        WebResponse<UserRegisterResponse> webResponse = response.getBody();
        assertNotNull(webResponse);

        // Verify metadata structure
        assertNotNull(webResponse.getMetadata());
        assertNotNull(webResponse.getMetadata().getRequestId());
        assertNotNull(webResponse.getMetadata().getTimestamp());
        assertEquals("/api/v1/users/register", webResponse.getMetadata().getPath());

        // Verify data structure
        assertNotNull(webResponse.getData());
        assertEquals("structuretest", webResponse.getData().username());
        assertEquals("Structure Test", webResponse.getData().name());
        assertEquals("User registered successfully", webResponse.getData().message());

        // Verify errors is null for successful response
        assertNull(webResponse.getErrors());
    }

    @Test
    void registerUser_VerifiesHttpStatus() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "statustest",
                "StatusTestPassw0rd!",
                "Status",
                "Test",
                "status@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("statustest"),
                Name.of("Status", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(201, response.getStatusCode().value());
    }

    @Test
    void registerUser_VerifiesRequestUriMapping() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "uritest",
                "UriTestPassword123!",
                "Uri",
                "Test",
                "uri@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("uritest"),
                Name.of("Uri", "Test")
        );

        String expectedUri = "/api/v1/users/register";
        when(httpServletRequest.getRequestURI()).thenReturn(expectedUri);
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response = userController.registerUser(request, httpServletRequest);

        // Then
        assertEquals(expectedUri, response.getBody().getMetadata().getPath());
        verify(httpServletRequest).getRequestURI();
    }

    @Test
    void registerUser_VerifiesRequestIdGeneration() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "requestidtest",
                "RequestIdTestPassw0rd!",
                "RequestId",
                "Test",
                "requestid@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("requestidtest"),
                Name.of("RequestId", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        ResponseEntity<WebResponse<UserRegisterResponse>> response1 = userController.registerUser(request, httpServletRequest);
        ResponseEntity<WebResponse<UserRegisterResponse>> response2 = userController.registerUser(request, httpServletRequest);

        // Then
        String requestId1 = response1.getBody().getMetadata().getRequestId();
        String requestId2 = response2.getBody().getMetadata().getRequestId();

        assertNotNull(requestId1);
        assertNotNull(requestId2);
        assertNotEquals(requestId1, requestId2); // Request IDs should be unique
    }

    @Test
    void registerUser_VerifiesOrderOfOperations() {
        // Given
        UserRegisterRequest request = new UserRegisterRequest(
                "ordertest",
                "OrderTestPassword123!",
                "Order",
                "Test",
                "order@test.com"
        );

        UserRegisterQuery mockQuery = new UserRegisterQuery(
                Username.of("ordertest"),
                Name.of("Order", "Test")
        );

        when(httpServletRequest.getRequestURI()).thenReturn("/api/v1/users/register");
        when(userUseCase.registerUser(any(UserRegisterCommand.class))).thenReturn(mockQuery);

        // When
        userController.registerUser(request, httpServletRequest);

        // Then - Verify the order of operations
        var inOrder = inOrder(validationService, userUseCase, httpServletRequest);
        inOrder.verify(validationService).validate(request);
        inOrder.verify(userUseCase).registerUser(any(UserRegisterCommand.class));
        inOrder.verify(httpServletRequest).getRequestURI();
    }
}