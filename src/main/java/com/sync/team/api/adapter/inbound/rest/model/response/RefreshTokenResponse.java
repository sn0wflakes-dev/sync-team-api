package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record RefreshTokenResponse(
    String message,
    String accessToken,
    String refreshToken,
    Long expiresIn
) {
}