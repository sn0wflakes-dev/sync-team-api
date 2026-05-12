package com.sync.team.api.application.inbound.query;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamsListQuery(
    String message,
    List<Object> teams,
    String type  // joined, requested, explore
) {
}