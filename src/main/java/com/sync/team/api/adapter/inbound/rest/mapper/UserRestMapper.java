package com.sync.team.api.adapter.inbound.rest.mapper;

import com.sync.team.api.adapter.inbound.rest.model.request.UserRegisterRequest;
import com.sync.team.api.adapter.inbound.rest.model.response.UserRegisterResponse;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.RawPassword;
import com.sync.team.api.core.domain.user.Username;

public class UserRestMapper {
    
    public static UserRegisterCommand requestToCommand(UserRegisterRequest request) {
        return new UserRegisterCommand(
                Username.of(request.username()),
                RawPassword.of(request.password()),
                Name.of(request.firstName(), request.lastName()),
                Email.of(request.email())
        );
    }
    
    public static UserRegisterResponse queryToResponse(UserRegisterQuery query) {
        return UserRegisterResponse.of(
                query.username().getValue(),
                query.name().getFullName()
        );
    }
}