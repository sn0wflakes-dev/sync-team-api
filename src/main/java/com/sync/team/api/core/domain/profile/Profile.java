package com.sync.team.api.core.domain.profile;

import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.Builder;

@Builder
public record Profile(
    SyncTeamId userId,
    Bio bio,
    Role role,
    Timestamp createdAt,
    Timestamp updatedAt
) {
    
    public Profile updateProfile(Bio newBio, Role newRole) {
        return Profile.builder()
            .userId(this.userId)
            .bio(newBio)
            .role(newRole)
            .createdAt(this.createdAt)
            .updatedAt(Timestamp.now())
            .build();
    }
    
    public static Profile create(SyncTeamId userId, Bio bio, Role role) {
        Timestamp now = Timestamp.now();
        return Profile.builder()
            .userId(userId)
            .bio(bio)
            .role(role)
            .createdAt(now)
            .updatedAt(now)
            .build();
    }
}