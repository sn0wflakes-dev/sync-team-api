package com.sync.team.api.application.inbound.query;

import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.Username;

public record UserRegisterQuery(
        Username username,
        Name name
) {
}
