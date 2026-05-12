package com.sync.team.api.core.domain.team;

import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.Builder;

import java.util.List;

@Builder
public record Team(
    TeamId teamId,
    TeamName teamName,
    TeamDescription description,
    TeamSlot slot,
    RecruitmentStatus recruitmentStatus,
    SyncTeamId ownerId,
    List<String> tags,
    Timestamp timestamp
) {
    
    public static Team create(
        TeamName teamName,
        TeamDescription description,
        int maxMembers,
        SyncTeamId ownerId,
        List<String> tags
    ) {
        return Team.builder()
            .teamId(TeamId.generate())
            .teamName(teamName)
            .description(description)
            .slot(TeamSlot.of(1, maxMembers)) // Owner counts as 1 member
            .recruitmentStatus(RecruitmentStatus.RECRUITING)
            .ownerId(ownerId)
            .tags(tags)
            .timestamp(Timestamp.now())
            .build();
    }
    
    public boolean isOwner(SyncTeamId userId) {
        return ownerId.equals(userId);
    }
    
    public boolean canJoin() {
        return recruitmentStatus == RecruitmentStatus.RECRUITING && slot.hasAvailableSlot();
    }
}