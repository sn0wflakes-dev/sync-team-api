package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

@Builder
public record UserRegisterResponse(
        String username,
        String name,
        String message
) {
    public static UserRegisterResponse of(String username, String fullName) {
        return new UserRegisterResponse(username, fullName, "User registered successfully");
    }
}