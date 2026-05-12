package com.sync.team.api.adapter.inbound.rest.mapper;

import com.sync.team.api.adapter.inbound.rest.model.request.ProfileUpdateRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.ProfileUpdateResponse;
import com.sync.team.api.application.inbound.command.ProfileUpdateCommand;
import com.sync.team.api.application.inbound.query.ProfileUpdateQuery;

public class ProfileRestMapper {
    
    public static ProfileUpdateCommand requestToCommand(ProfileUpdateRequest request, String userId) {
        return ProfileUpdateCommand.builder()
            .userId(userId)
            .bio(request.getBio())
            .role(request.getRole())
            .build();
    }
    
    public static ProfileUpdateResponse queryToResponse(ProfileUpdateQuery query) {
        return ProfileUpdateResponse.builder()
            .message(query.message())
            .build();
    }
}