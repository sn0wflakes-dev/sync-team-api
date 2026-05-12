package com.sync.team.api.application.inbound.query;

import lombok.Builder;

@Builder
public record CreateTeamQuery(
    String teamId,
    String message
) {
}