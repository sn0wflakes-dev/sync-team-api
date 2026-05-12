package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record JoinTeamResponse(
    String message,
    String teamId,
    String status
) {
}