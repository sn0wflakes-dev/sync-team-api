package com.sync.team.api.application.outbound;

import com.sync.team.api.core.domain.team.Team;
import com.sync.team.api.core.domain.team.TeamId;
import com.sync.team.api.core.domain.team.TeamWithProfiles;
import com.sync.team.api.core.domain.user.SyncTeamId;

import java.util.List;
import java.util.Optional;

public interface TeamRepository {
    void save(Team team);
    void saveTeamMember(TeamId teamId, SyncTeamId userId, String status);
    Optional<Team> findById(TeamId teamId);
    List<TeamWithProfiles> findTeamsByUserIdAndStatus(SyncTeamId userId, String status);
    List<Team> findTeamsToExplore(SyncTeamId excludeUserId, Integer limit);
    void deleteById(TeamId teamId);
    Optional<TeamWithProfiles> findTeamDetailById(TeamId teamId, SyncTeamId userId, String status);
    boolean isUserInTeam(TeamId teamId, SyncTeamId userId);
    boolean hasUserRequestedToJoin(TeamId teamId, SyncTeamId userId);
    void updateTeam(Team team);
    Optional<SyncTeamId> findUserIdByUsername(String username);
    void updateTeamMemberStatus(TeamId teamId, SyncTeamId userId, String newStatus);
    void removeTeamMember(TeamId teamId, SyncTeamId userId);
    List<Object> findTeamMembers(TeamId teamId);
    void updateTeamOwner(TeamId teamId, SyncTeamId newOwnerId);
    Optional<String> findUserEmailById(SyncTeamId userId);
    Optional<String> findUsernameById(SyncTeamId userId);
    List<String> findTeamMemberEmails(TeamId teamId);
}