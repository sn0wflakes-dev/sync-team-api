package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record UpdateTeamResponse(
    String message,
    String teamId,
    String teamName
) {
}