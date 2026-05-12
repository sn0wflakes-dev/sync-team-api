package com.sync.team.api.core.domain.event;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class TeamMemberRemovedEvent implements DomainEvent {
    private final String teamId;
    private final String teamName;
    private final String removedUserId;
    private final String removedUsername;
    private final String removedUserEmail;
    private final String ownerId;
    private final String ownerEmail;
    private final String ownerUsername;
    @Builder.Default
    private final LocalDateTime occurredAt = LocalDateTime.now();
    
    @Override
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}