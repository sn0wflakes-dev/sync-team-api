package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamsListResponse(
    String message,
    List<Object> teams  // Generic object to handle different team response types
) {
}