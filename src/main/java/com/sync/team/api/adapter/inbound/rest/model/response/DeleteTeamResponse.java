package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record DeleteTeamResponse(
    String message,
    String teamId
) {
}