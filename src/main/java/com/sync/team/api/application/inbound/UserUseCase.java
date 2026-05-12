package com.sync.team.api.application.inbound;

import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;

public interface UserUseCase {
    UserRegisterQuery registerUser(UserRegisterCommand command);
}
