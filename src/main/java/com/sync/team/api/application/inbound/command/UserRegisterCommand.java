package com.sync.team.api.application.inbound.command;

import com.sync.team.api.core.domain.user.*;

public record UserRegisterCommand(
        Username username,
        RawPassword password,
        Name name,
        Email email
) {
}
