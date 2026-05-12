package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record LoginResponse(
    String message,
    UserProfile profile,
    String accessToken,
    String refreshToken,
    Long expiresIn
) {
    @Builder
    public record UserProfile(
        String id,
        String username,
        String profileUrl
    ) {}
}