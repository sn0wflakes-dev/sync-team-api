package com.sync.team.api.core.domain.event;

import com.sync.team.api.core.domain.otp.OtpCode;
import com.sync.team.api.core.domain.otp.OtpType;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.SyncTeamId;
import com.sync.team.api.core.domain.user.Username;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OtpGeneratedEvent implements DomainEvent {
    private final SyncTeamId userId;
    private final Username username;
    private final Name name;
    private final Email email;
    private final OtpCode otpCode;
    private final OtpType otpType;
    private final LocalDateTime expiresAt;
    private final LocalDateTime generatedAt;
    
    @Override
    public LocalDateTime getOccurredAt() {
        return generatedAt;
    }
}