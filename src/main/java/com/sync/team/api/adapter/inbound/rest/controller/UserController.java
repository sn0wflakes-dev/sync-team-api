package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.mapper.UserRestMapper;
import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.UserRegisterRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.UserRegisterResponse;
import com.sync.team.api.application.inbound.UserUseCase;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.application.service.ValidationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.UUID;

@Tag(name = "User Management", description = "User registration and account management APIs")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final ValidationService validationService;
    private final UserUseCase userUseCase;

    public UserController(ValidationService validationService, UserUseCase userUseCase) {
        this.validationService = validationService;
        this.userUseCase = userUseCase;
    }

    @Operation(
            summary = "Register new user",
            description = "Creates a new user account with email verification and welcome notification"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201", 
                    description = "User registered successfully",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = WebResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400", 
                    description = "Validation failed or invalid request data"
            ),
            @ApiResponse(
                    responseCode = "409", 
                    description = "Username or email already exists"
            )
    })
    @PostMapping("/register")
    public ResponseEntity<WebResponse<UserRegisterResponse>> registerUser(
            @Parameter(description = "User registration data", required = true)
            @Valid @RequestBody UserRegisterRequest request,
            HttpServletRequest httpServletRequest
    ) {
        validationService.validate(request);

        UserRegisterCommand command = UserRestMapper.requestToCommand(request);
        UserRegisterQuery query = userUseCase.registerUser(command);
        UserRegisterResponse data = UserRestMapper.queryToResponse(query);

        WebResponse<UserRegisterResponse> apiResponse = WebResponse.<UserRegisterResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(OffsetDateTime.now().toString())
                        .path(httpServletRequest.getRequestURI())
                        .build())
                .data(UserRegisterResponse.builder()
                        .username(data.username())
                        .name(data.name())
                        .message(data.message())
                        .build())
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }
}