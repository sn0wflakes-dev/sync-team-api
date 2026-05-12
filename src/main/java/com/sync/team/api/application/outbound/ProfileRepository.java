package com.sync.team.api.application.outbound;

import com.sync.team.api.core.domain.profile.Profile;
import com.sync.team.api.core.domain.user.SyncTeamId;

import java.util.Optional;

public interface ProfileRepository {
    void save(Profile profile);
    Optional<Profile> findByUserId(SyncTeamId userId);
    void deleteByUserId(SyncTeamId userId);
}