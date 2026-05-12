package com.sync.team.api.application.inbound;

import com.sync.team.api.application.inbound.command.CreateTeamCommand;
import com.sync.team.api.application.inbound.command.TeamsListCommand;
import com.sync.team.api.application.inbound.query.CreateTeamQuery;
import com.sync.team.api.application.inbound.query.TeamsListQuery;

public interface TeamUseCase {
    TeamsListQuery getTeamsList(TeamsListCommand command);
    CreateTeamQuery createTeam(CreateTeamCommand command);
    Object getTeamDetail(String teamId, String userId, String status);
    Object joinTeam(String teamId, String userId);
    Object updateTeam(String teamId, String ownerId, String teamName, String teamDescription, String requirements, String tag);
    Object deleteTeam(String teamId, String ownerId);
    Object processApplicant(String teamId, String ownerId, String username, String request);
    Object getTeamMembers(String teamId, String userId);
    Object leaveTeam(String teamId, String userId);
    Object removeMember(String teamId, String ownerId, String targetUserId);
    Object transferOwnership(String teamId, String ownerId, String newOwnerId);
}