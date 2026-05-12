package com.sync.team.api.application.inbound.command;

import lombok.Builder;

@Builder
public record TeamsListCommand(
    String userId,
    String status,  // joined, requested
    String excludeUserId,
    Integer limit
) {
}