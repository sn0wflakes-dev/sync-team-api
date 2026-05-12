package com.sync.team.api.core.domain.event;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class TeamJoinAcceptedEvent implements DomainEvent {
    private final String teamId;
    private final String teamName;
    private final String userId;
    private final String username;
    private final String userEmail;
    private final String ownerId;
    private final String ownerEmail;
    private final List<String> existingMemberEmails;
    @Builder.Default
    private final LocalDateTime occurredAt = LocalDateTime.now();
    
    @Override
    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }
}