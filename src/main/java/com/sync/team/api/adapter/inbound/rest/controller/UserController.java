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

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final ValidationService validationService;
    private final UserUseCase userUseCase;

    public UserController(ValidationService validationService, UserUseCase userUseCase) {
        this.validationService = validationService;
        this.userUseCase = userUseCase;
    }

    @PostMapping("/register")
    public ResponseEntity<WebResponse<UserRegisterResponse>> registerUser(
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