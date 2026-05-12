package com.sync.team.api.application.inbound.command;

import lombok.Builder;

@Builder
public record ProfileUpdateCommand(
    String userId,
    String bio,
    String role
) {
}