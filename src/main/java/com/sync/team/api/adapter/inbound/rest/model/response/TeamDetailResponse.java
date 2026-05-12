package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

import java.time.OffsetDateTime;
import java.util.List;

@Builder
public record TeamDetailResponse(
    String message,
    TeamData teams
) {
    @Builder
    public record TeamData(
        String id,
        String teamName,
        String slotTeam,
        String description,
        String requirements,
        OffsetDateTime createdAt,
        List<TagItem> listTag,
        List<ProfileData> profileList // Only for team members view
    ) {}
    
    @Builder 
    public record TagItem(
        String tag
    ) {}
    
    @Builder
    public record ProfileData(
        String profileUrl,
        String name,
        OffsetDateTime joinedAt
    ) {}
}