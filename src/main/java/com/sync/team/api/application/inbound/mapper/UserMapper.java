package com.sync.team.api.application.inbound.mapper;

import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.core.domain.user.HashedPassword;
import com.sync.team.api.core.domain.user.User;

public class UserMapper {
    public static User registerCommandToDomain(UserRegisterCommand command, HashedPassword hashedPassword) {
        return User.create(
                command.name(),
                command.username(),
                command.email(),
                hashedPassword
        );
    }

    public static UserRegisterQuery userDomainToRegisterQuery(User user) {
        return new UserRegisterQuery(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getEmail()
        );
    }
}
