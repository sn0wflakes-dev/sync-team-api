package com.sync.team.api.adapter.inbound.event;

import com.sync.team.api.application.outbound.email.EmailService;
import com.sync.team.api.core.domain.email.EmailMessage;
import com.sync.team.api.core.domain.email.EmailType;
import com.sync.team.api.core.domain.event.OtpGeneratedEvent;
import com.sync.team.api.core.domain.otp.OtpType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class OtpEventListener {
    
    private final EmailService emailService;
    
    @Async("eventTaskExecutor")
    @EventListener
    public void handleOtpGenerated(OtpGeneratedEvent event) {
        log.info("Processing OTP generated event for user: {}, type: {}", 
                 event.getUserId().getValue(), event.getOtpType());
        
        try {
            EmailMessage otpEmail = buildOtpEmail(event);
            emailService.sendEmail(otpEmail);
            log.info("OTP email sent successfully to: {}, type: {}", 
                     event.getEmail().getValue(), event.getOtpType());
            
        } catch (Exception e) {
            log.error("Failed to send OTP email to user: {}, type: {}, error: {}", 
                     event.getUserId().getValue(), event.getOtpType(), e.getMessage());
        }
    }
    
    private EmailMessage buildOtpEmail(OtpGeneratedEvent event) {
        return EmailMessage.builder()
                .to(event.getEmail().getValue())
                .templateName(getTemplateName(event.getOtpType()))
                .emailType(getEmailType(event.getOtpType()))
                .variables(Map.of(
                        "username", event.getUsername().getValue(),
                        "fullName", event.getName().getFullName(),
                        "otpCode", event.getOtpCode().getValue(),
                        "expirationMinutes", calculateExpirationMinutes(event),
                        "generatedAt", event.getGeneratedAt().toString()
                ))
                .build();
    }
    
    private String getTemplateName(OtpType otpType) {
        return switch (otpType) {
            case EMAIL_VERIFICATION -> "email/otp-verification";
            case PASSWORD_RESET -> "email/password-reset";
            case TWO_FACTOR_AUTH -> "email/two-factor-auth";
        };
    }
    
    private EmailType getEmailType(OtpType otpType) {
        return switch (otpType) {
            case EMAIL_VERIFICATION -> EmailType.OTP_VERIFICATION;
            case PASSWORD_RESET -> EmailType.PASSWORD_RESET;
            case TWO_FACTOR_AUTH -> EmailType.OTP_VERIFICATION;
        };
    }
    
    private long calculateExpirationMinutes(OtpGeneratedEvent event) {
        return java.time.Duration.between(
                event.getGeneratedAt(),
                event.getExpiresAt()
        ).toMinutes();
    }
}