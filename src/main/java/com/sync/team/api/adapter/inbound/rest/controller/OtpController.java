package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.GenerateOtpRequest;
import com.sync.team.api.adapter.inbound.rest.model.request.VerifyOtpRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.GenerateOtpResponse;
import com.sync.team.api.adapter.inbound.rest.model.response.VerifyOtpResponse;
import com.sync.team.api.adapter.outbound.database.jpa.repository.UserJpaRepository;
import com.sync.team.api.application.service.OtpService;
import com.sync.team.api.application.service.ValidationService;
import com.sync.team.api.core.domain.otp.OtpCode;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.SyncTeamId;
import com.sync.team.api.core.domain.user.Username;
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
@RequestMapping("/api/otp")
@RequiredArgsConstructor
public class OtpController {
    
    private final OtpService otpService;
    private final ValidationService validationService;
    private final UserJpaRepository userJpaRepository;
    
    @PostMapping("/generate")
    public ResponseEntity<WebResponse<GenerateOtpResponse>> generateOtp(
            @Valid @RequestBody GenerateOtpRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Generating OTP for email: {}", request.getEmail());
        
        validationService.validate(request);
        
        // Find user by email
        var userEntity = userJpaRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found with email: " + request.getEmail()));
        
        // Convert to domain objects
        SyncTeamId userId = SyncTeamId.of(userEntity.getUserId());
        Username username = Username.of(userEntity.getUsername());
        Name name = Name.of(userEntity.getFirstName(), userEntity.getLastName());
        Email email = Email.of(userEntity.getEmail());
        
        // Generate OTP
        otpService.generateEmailVerificationOtp(userId, username, name, email);
        
        GenerateOtpResponse response = new GenerateOtpResponse(
                request.getEmail(),
                "OTP has been sent to your email address",
                10 // 10 minutes expiration
        );
        
        WebResponse<GenerateOtpResponse> webResponse = WebResponse.<GenerateOtpResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();
        
        return ResponseEntity.status(HttpStatus.OK).body(webResponse);
    }
    
    @PostMapping("/verify")
    public ResponseEntity<WebResponse<VerifyOtpResponse>> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpRequest) {
        
        log.info("Verifying OTP for email: {}", request.getEmail());
        
        validationService.validate(request);
        
        Email email = Email.of(request.getEmail());
        OtpCode otpCode = OtpCode.of(request.getOtpCode());
        
        boolean isVerified = otpService.verifyEmailOtp(email, otpCode);
        
        VerifyOtpResponse response = new VerifyOtpResponse(
                request.getEmail(),
                isVerified ? "Email verified successfully" : "Invalid or expired OTP",
                isVerified
        );
        
        WebResponse<VerifyOtpResponse> webResponse = WebResponse.<VerifyOtpResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();
        
        HttpStatus status = isVerified ? HttpStatus.OK : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(webResponse);
    }
}