package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record TeamRequestedResponse(
    String id,
    String teamName,
    String slotTeam,
    String description,
    String createdAt,
    List<TeamTagResponse> listTag
) {
}

@Builder
record TeamTagResponse(
    String tag
) {
}