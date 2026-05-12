package com.sync.team.api.application.inbound.command;

import lombok.Builder;

@Builder
public record CreateTeamCommand(
    String teamName,
    String teamDescription,
    Integer teamCount,
    String requirements,
    String tag,
    String ownerId
) {
}