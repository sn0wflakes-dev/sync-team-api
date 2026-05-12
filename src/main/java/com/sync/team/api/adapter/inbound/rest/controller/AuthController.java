package com.sync.team.api.adapter.inbound.rest.controller;

import com.sync.team.api.adapter.inbound.rest.model.WebResponse;
import com.sync.team.api.adapter.inbound.rest.model.request.LoginRequest;
import com.sync.team.api.adapter.inbound.rest.model.request.RefreshTokenRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.LoginResponse;
import com.sync.team.api.adapter.inbound.rest.model.response.LogoutResponse;
import com.sync.team.api.adapter.inbound.rest.model.response.RefreshTokenResponse;
import com.sync.team.api.adapter.outbound.database.jpa.entity.UserEntity;
import com.sync.team.api.adapter.outbound.database.jpa.repository.UserJpaRepository;
import com.sync.team.api.infra.security.JwtService;
import com.sync.team.api.infra.security.TokenBlacklistService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/login")
    public ResponseEntity<WebResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {

        log.info("Login attempt for user: {}", request.getUsername());

        try {
            // Find user by username or email
            UserEntity user = userJpaRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                    .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

            // Verify password
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BadCredentialsException("Invalid username or password");
            }

            // Generate tokens
            String accessToken = jwtService.generateAccessToken(user.getUserId(), user.getUsername(), user.getEmail());
            String refreshToken = jwtService.generateRefreshToken(user.getUserId(), user.getUsername());

            LoginResponse.UserProfile profile = LoginResponse.UserProfile.builder()
                    .id(user.getUserId())
                    .username(user.getUsername())
                    .profileUrl(null) // Can be extended to include profile picture URL
                    .build();

            LoginResponse response = LoginResponse.builder()
                    .message("Login berhasil")
                    .profile(profile)
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(jwtService.getAccessTokenExpiration())
                    .build();

            WebResponse<LoginResponse> webResponse = WebResponse.<LoginResponse>builder()
                    .metadata(WebResponse.Metadata.builder()
                            .requestId(UUID.randomUUID().toString())
                            .timestamp(LocalDateTime.now().toString())
                            .path(httpRequest.getRequestURI())
                            .build())
                    .data(response)
                    .build();

            log.info("Login successful for user: {}", user.getUsername());
            return ResponseEntity.ok(webResponse);

        } catch (BadCredentialsException e) {
            log.warn("Login failed for user: {} - {}", request.getUsername(), e.getMessage());
            
            WebResponse<LoginResponse> errorResponse = WebResponse.<LoginResponse>builder()
                    .metadata(WebResponse.Metadata.builder()
                            .requestId(UUID.randomUUID().toString())
                            .timestamp(LocalDateTime.now().toString())
                            .path(httpRequest.getRequestURI())
                            .build())
                    .errors(WebResponse.Errors.builder()
                            .errorCode("INVALID_CREDENTIALS")
                            .message("Username atau password tidak sesuai")
                            .build())
                    .build();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<WebResponse<LogoutResponse>> logout(HttpServletRequest httpRequest) {
        
        String authHeader = httpRequest.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenBlacklistService.blacklistToken(token);
            log.info("User logged out successfully");
        }

        LogoutResponse response = LogoutResponse.builder()
                .message("Logout berhasil")
                .build();

        WebResponse<LogoutResponse> webResponse = WebResponse.<LogoutResponse>builder()
                .metadata(WebResponse.Metadata.builder()
                        .requestId(UUID.randomUUID().toString())
                        .timestamp(LocalDateTime.now().toString())
                        .path(httpRequest.getRequestURI())
                        .build())
                .data(response)
                .build();

        return ResponseEntity.ok(webResponse);
    }

    @PostMapping("/refresh")
    public ResponseEntity<WebResponse<RefreshTokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest) {

        try {
            String refreshToken = request.getRefreshToken();

            // Validate refresh token
            if (!jwtService.isRefreshToken(refreshToken)) {
                throw new BadCredentialsException("Invalid refresh token type");
            }

            String username = jwtService.extractUsername(refreshToken);
            UserEntity user = userJpaRepository.findByUsername(username)
                    .orElseThrow(() -> new BadCredentialsException("User not found"));

            if (!jwtService.isTokenValid(refreshToken, username)) {
                throw new BadCredentialsException("Invalid or expired refresh token");
            }

            // Check if token is blacklisted
            if (tokenBlacklistService.isTokenBlacklisted(refreshToken)) {
                throw new BadCredentialsException("Refresh token has been revoked");
            }

            // Generate new tokens
            String newAccessToken = jwtService.generateAccessToken(user.getUserId(), user.getUsername(), user.getEmail());
            String newRefreshToken = jwtService.generateRefreshToken(user.getUserId(), user.getUsername());

            // Blacklist the old refresh token
            tokenBlacklistService.blacklistToken(refreshToken);

            RefreshTokenResponse response = RefreshTokenResponse.builder()
                    .message("Token berhasil diperbaharui")
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .expiresIn(jwtService.getAccessTokenExpiration())
                    .build();

            WebResponse<RefreshTokenResponse> webResponse = WebResponse.<RefreshTokenResponse>builder()
                    .metadata(WebResponse.Metadata.builder()
                            .requestId(UUID.randomUUID().toString())
                            .timestamp(LocalDateTime.now().toString())
                            .path(httpRequest.getRequestURI())
                            .build())
                    .data(response)
                    .build();

            log.info("Token refreshed successfully for user: {}", username);
            return ResponseEntity.ok(webResponse);

        } catch (Exception e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            
            WebResponse<RefreshTokenResponse> errorResponse = WebResponse.<RefreshTokenResponse>builder()
                    .metadata(WebResponse.Metadata.builder()
                            .requestId(UUID.randomUUID().toString())
                            .timestamp(LocalDateTime.now().toString())
                            .path(httpRequest.getRequestURI())
                            .build())
                    .errors(WebResponse.Errors.builder()
                            .errorCode("INVALID_REFRESH_TOKEN")
                            .message("Refresh token tidak valid atau sudah kadaluarsa")
                            .build())
                    .build();

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
}