package com.sync.team.api.application.inbound.query;

import lombok.Builder;

@Builder
public record ProfileUpdateQuery(
    String message
) {
}