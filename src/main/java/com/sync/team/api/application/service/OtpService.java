package com.sync.team.api.application.service;

import com.sync.team.api.application.outbound.event.DomainEventPublisher;
import com.sync.team.api.application.outbound.otp.OtpRepository;
import com.sync.team.api.core.domain.event.OtpGeneratedEvent;
import com.sync.team.api.core.domain.otp.Otp;
import com.sync.team.api.core.domain.otp.OtpCode;
import com.sync.team.api.core.domain.otp.OtpType;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.SyncTeamId;
import com.sync.team.api.core.domain.user.Username;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {
    
    private final OtpRepository otpRepository;
    private final DomainEventPublisher eventPublisher;
    private final UserVerificationService userVerificationService;
    
    public void generateEmailVerificationOtp(SyncTeamId userId, Username username, Name name, Email email) {
        log.info("Generating email verification OTP for user: {}", userId.getValue());
        
        // Delete any existing OTP for this user
        otpRepository.deleteByUserIdAndType(userId, OtpType.EMAIL_VERIFICATION);
        
        // Create new OTP
        Otp otp = Otp.createEmailVerification(userId, email);
        otpRepository.save(otp);
        
        // Publish event for email sending
        OtpGeneratedEvent event = OtpGeneratedEvent.builder()
                .userId(userId)
                .username(username)
                .name(name)
                .email(email)
                .otpCode(otp.getCode())
                .otpType(otp.getType())
                .expiresAt(otp.getExpiresAt())
                .generatedAt(LocalDateTime.now())
                .build();
        
        eventPublisher.publish(event);
        log.info("Email verification OTP generated successfully for user: {}", userId.getValue());
    }
    
    public boolean verifyEmailOtp(Email email, OtpCode otpCode) {
        log.info("Verifying email OTP for email: {}", email.getValue());
        
        Optional<Otp> otpOptional = otpRepository.findByEmailAndCodeAndType(email, otpCode, OtpType.EMAIL_VERIFICATION);
        
        if (otpOptional.isEmpty()) {
            log.warn("OTP not found for email: {} and code: {}", email.getValue(), otpCode.getValue());
            return false;
        }
        
        Otp otp = otpOptional.get();
        
        if (!otp.isValid()) {
            log.warn("Invalid OTP for email: {}, expired: {}, used: {}", 
                     email.getValue(), otp.isExpired(), otp.isUsed());
            return false;
        }
        
        // Mark OTP as used
        otpRepository.markAsUsed(otp.getUserId(), OtpType.EMAIL_VERIFICATION);
        
        // Mark user as verified if this is email verification
        if (otp.getType() == OtpType.EMAIL_VERIFICATION) {
            userVerificationService.markUserAsVerified(email);
        }
        
        log.info("Email OTP verified successfully for email: {}", email.getValue());
        return true;
    }
    
    public void generatePasswordResetOtp(SyncTeamId userId, Username username, Name name, Email email) {
        log.info("Generating password reset OTP for user: {}", userId.getValue());
        
        // Delete any existing OTP for this user
        otpRepository.deleteByUserIdAndType(userId, OtpType.PASSWORD_RESET);
        
        // Create new OTP
        Otp otp = Otp.createPasswordReset(userId, email);
        otpRepository.save(otp);
        
        // Publish event for email sending
        OtpGeneratedEvent event = OtpGeneratedEvent.builder()
                .userId(userId)
                .username(username)
                .name(name)
                .email(email)
                .otpCode(otp.getCode())
                .otpType(otp.getType())
                .expiresAt(otp.getExpiresAt())
                .generatedAt(LocalDateTime.now())
                .build();
        
        eventPublisher.publish(event);
        log.info("Password reset OTP generated successfully for user: {}", userId.getValue());
    }
}