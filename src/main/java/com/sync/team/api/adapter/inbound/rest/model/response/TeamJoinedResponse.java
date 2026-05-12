package com.sync.team.api.adapter.inbound.rest.model.response;

import lombok.Builder;

import java.util.List;

@Builder
public record TeamJoinedResponse(
    String id,
    String teamName,
    String slotTeam,
    String description,
    String statusRecruitment,
    List<TeamProfileResponse> profileList
) {
}

@Builder
record TeamProfileResponse(
    String presignedUrl
) {
}