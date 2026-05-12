package com.sync.team.api.core.domain.event;

import com.sync.team.api.core.domain.user.SyncTeamId;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.Username;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class UserRegisteredEvent implements DomainEvent {
    private final SyncTeamId userId;
    private final Username username;
    private final Email email;
    private final Name name;
    private final LocalDateTime registeredAt;
    
    @Override
    public LocalDateTime getOccurredAt() {
        return registeredAt;
    }
}