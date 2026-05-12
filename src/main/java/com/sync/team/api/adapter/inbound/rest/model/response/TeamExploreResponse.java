package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamExploreResponse(
    String id,
    String teamName,
    String slotTeam,
    String description,
    String createdAt,
    List<TeamTagResponse> listTag
) {
}