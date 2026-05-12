package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.CreateTeamRequest;
import com.sync.team.api.adapter.inbound.rest.model.request.JoinTeamRequest;
import com.sync.team.api.adapter.inbound.rest.model.request.UpdateTeamRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.*;
import com.sync.team.api.adapter.inbound.rest.model.response.TeamsListResponse;
import com.sync.team.api.application.inbound.TeamUseCase;
import com.sync.team.api.application.inbound.command.CreateTeamCommand;
import com.sync.team.api.application.inbound.command.TeamsListCommand;
import com.sync.team.api.application.inbound.query.CreateTeamQuery;
import com.sync.team.api.application.inbound.query.TeamsListQuery;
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
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {
    
    private final TeamUseCase teamUseCase;
    
    @GetMapping
    public ResponseEntity<WebResponse<TeamsListResponse>> getTeamsList(
            @RequestParam(required = false) String userId,
            @RequestParam(required = false) String status,
            @RequestParam(name = "exclude[userId]", required = false) String excludeUserId,
            @RequestParam(required = false) Integer limit,
            HttpServletRequest httpRequest) {
        
        log.info("Getting teams list - userId: {}, status: {}, excludeUserId: {}, limit: {}", 
                userId, status, excludeUserId, limit);
        
        TeamsListCommand command = TeamsListCommand.builder()
            .userId(userId)
            .status(status)
            .excludeUserId(excludeUserId)
            .limit(limit)
            .build();
        
        TeamsListQuery query = teamUseCase.getTeamsList(command);
        
        TeamsListResponse response = TeamsListResponse.builder()
            .message(query.message())
            .teams(query.teams())
            .build();
        
        WebResponse<TeamsListResponse> webResponse = WebResponse.<TeamsListResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();
        
        return ResponseEntity.status(HttpStatus.OK).body(webResponse);
    }
    
    @PostMapping
    public ResponseEntity<WebResponse<CreateTeamResponse>> createTeam(
            @Valid @RequestBody CreateTeamRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Creating team: {}", request.getTeamName());
        
        // Extract user ID from JWT token (added by JwtAuthenticationFilter)
        String ownerId = (String) httpRequest.getAttribute("userId");
        if (ownerId == null) {
            // Fallback for testing - in production this should never happen
            ownerId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        CreateTeamCommand command = CreateTeamCommand.builder()
            .teamName(request.getTeamName())
            .teamDescription(request.getTeamDescription())
            .teamCount(request.getTeamCount())
            .requirements(request.getRequirements())
            .tag(request.getTag())
            .ownerId(ownerId)
            .build();
        
        CreateTeamQuery query = teamUseCase.createTeam(command);
        
        CreateTeamResponse response = CreateTeamResponse.builder()
            .teamId(query.teamId())
            .message(query.message())
            .build();
        
        WebResponse<CreateTeamResponse> webResponse = WebResponse.<CreateTeamResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(webResponse);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<WebResponse<Object>> getTeamDetail(
            @PathVariable String id,
            @RequestParam(required = false) String status,
            HttpServletRequest httpRequest) {
        
        log.info("Getting team detail for id: {}, status: {}", id, status);
        
        // Extract user ID from JWT token if available
        String userId = (String) httpRequest.getAttribute("userId");
        
        Object result = teamUseCase.getTeamDetail(id, userId, status);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @PutMapping("/join/{id}")
    public ResponseEntity<WebResponse<Object>> joinTeam(
            @PathVariable String id,
            @Valid @RequestBody JoinTeamRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Join team request for team: {}", id);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        if (userId == null) {
            // Fallback for testing
            userId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.joinTeam(id, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @PutMapping("/{id}/update")
    public ResponseEntity<WebResponse<Object>> updateTeam(
            @PathVariable String id,
            @Valid @RequestBody UpdateTeamRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Update team request for team: {}", id);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        if (userId == null) {
            // Fallback for testing
            userId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.updateTeam(id, userId, 
                request.getTeamName(), request.getTeamDescription(), 
                request.getRequirements(), request.getTag());
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<WebResponse<Object>> deleteTeam(
            @PathVariable String id,
            HttpServletRequest httpRequest) {
        
        log.info("Delete team request for team: {}", id);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        if (userId == null) {
            // Fallback for testing
            userId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.deleteTeam(id, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<WebResponse<Object>> processApplicant(
            @PathVariable String id,
            @RequestParam String username,
            @RequestParam String request,
            HttpServletRequest httpRequest) {
        
        log.info("Process applicant {} for team: {} with request: {}", username, id, request);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        if (userId == null) {
            // Fallback for testing
            userId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.processApplicant(id, userId, username, request);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @GetMapping("/{id}/members")
    public ResponseEntity<WebResponse<Object>> getTeamMembers(
            @PathVariable String id,
            HttpServletRequest httpRequest) {
        
        log.info("Get team members for team: {}", id);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        
        Object result = teamUseCase.getTeamMembers(id, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @DeleteMapping("/{id}/members")
    public ResponseEntity<WebResponse<Object>> leaveTeam(
            @PathVariable String id,
            HttpServletRequest httpRequest) {
        
        log.info("Leave team request for team: {}", id);
        
        // Extract user ID from JWT token
        String userId = (String) httpRequest.getAttribute("userId");
        if (userId == null) {
            // Fallback for testing
            userId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.leaveTeam(id, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<WebResponse<Object>> removeMember(
            @PathVariable String id,
            @PathVariable String userId,
            HttpServletRequest httpRequest) {
        
        log.info("Remove member {} from team: {}", userId, id);
        
        // Extract owner ID from JWT token
        String ownerId = (String) httpRequest.getAttribute("userId");
        if (ownerId == null) {
            // Fallback for testing
            ownerId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.removeMember(id, ownerId, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
    
    @PutMapping("/{id}/transfer-ownership/{userId}")
    public ResponseEntity<WebResponse<Object>> transferOwnership(
            @PathVariable String id,
            @PathVariable String userId,
            HttpServletRequest httpRequest) {
        
        log.info("Transfer ownership of team {} to user: {}", id, userId);
        
        // Extract owner ID from JWT token
        String ownerId = (String) httpRequest.getAttribute("userId");
        if (ownerId == null) {
            // Fallback for testing
            ownerId = "072df530-471a-42bb-90aa-d6e298d4ea7d";
        }
        
        Object result = teamUseCase.transferOwnership(id, ownerId, userId);
        
        WebResponse<Object> webResponse = WebResponse.<Object>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(result)
                .build();
        
        return ResponseEntity.ok(webResponse);
    }
}