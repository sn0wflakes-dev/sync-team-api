package com.sync.team.api.core.domain.otp;

import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class Otp {
    private final SyncTeamId userId;
    private final Email email;
    private final OtpCode code;
    private final OtpType type;
    private final LocalDateTime generatedAt;
    private final LocalDateTime expiresAt;
    private final boolean isUsed;
    
    public static Otp createEmailVerification(SyncTeamId userId, Email email) {
        LocalDateTime now = LocalDateTime.now();
        return Otp.builder()
                .userId(userId)
                .email(email)
                .code(OtpCode.generate())
                .type(OtpType.EMAIL_VERIFICATION)
                .generatedAt(now)
                .expiresAt(now.plusMinutes(10)) // OTP expires in 10 minutes
                .isUsed(false)
                .build();
    }
    
    public static Otp createPasswordReset(SyncTeamId userId, Email email) {
        LocalDateTime now = LocalDateTime.now();
        return Otp.builder()
                .userId(userId)
                .email(email)
                .code(OtpCode.generate())
                .type(OtpType.PASSWORD_RESET)
                .generatedAt(now)
                .expiresAt(now.plusMinutes(15)) // Password reset OTP expires in 15 minutes
                .isUsed(false)
                .build();
    }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    public boolean isValid() {
        return !isUsed && !isExpired();
    }
    
    public Otp markAsUsed() {
        return Otp.builder()
                .userId(this.userId)
                .email(this.email)
                .code(this.code)
                .type(this.type)
                .generatedAt(this.generatedAt)
                .expiresAt(this.expiresAt)
                .isUsed(true)
                .build();
    }
}