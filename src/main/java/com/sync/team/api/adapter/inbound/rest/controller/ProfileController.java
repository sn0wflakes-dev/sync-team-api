package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.mapper.ProfileRestMapper;
import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.ProfileUpdateRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.ProfileUpdateResponse;
import com.sync.team.api.application.inbound.ProfileUseCase;
import com.sync.team.api.application.inbound.command.ProfileUpdateCommand;
import com.sync.team.api.application.inbound.query.ProfileUpdateQuery;
import com.sync.team.api.application.service.ValidationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class ProfileController {
    
    private final ValidationService validationService;
    private final ProfileUseCase profileUseCase;
    
    @PutMapping("/profile")
    public ResponseEntity<WebResponse<ProfileUpdateResponse>> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Updating profile with bio length: {} and role: {}", 
                request.getBio().length(), request.getRole());
        
        validationService.validate(request);
        
        // TODO: Get actual user ID from authentication context
        // For now, using a placeholder - this should be replaced with actual JWT parsing
        String userId = "temp-user-id-from-jwt";
        
        ProfileUpdateCommand command = ProfileRestMapper.requestToCommand(request, userId);
        ProfileUpdateQuery query = profileUseCase.updateProfile(command);
        ProfileUpdateResponse response = ProfileRestMapper.queryToResponse(query);
        
        WebResponse<ProfileUpdateResponse> webResponse = WebResponse.<ProfileUpdateResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();
        
        return ResponseEntity.status(HttpStatus.OK).body(webResponse);
    }
}