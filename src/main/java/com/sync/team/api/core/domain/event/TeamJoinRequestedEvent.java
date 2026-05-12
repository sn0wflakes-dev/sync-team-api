package com.sync.team.api.core.domain.event;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TeamJoinRequestedEvent implements DomainEvent {
    private final String teamId;
    private final String teamName;
    private final String userId;
    private final String username;
    private final String userEmail;
    private final String ownerId;
    private final String ownerEmail;
    @Builder.Default
    private final LocalDateTime occurredAt = LocalDateTime.now();
    
    @Override
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}