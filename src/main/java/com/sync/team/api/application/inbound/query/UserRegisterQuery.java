package com.sync.team.api.application.inbound.query;

import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.Name;
import com.sync.team.api.core.domain.user.SyncTeamId;
import com.sync.team.api.core.domain.user.Username;

public record UserRegisterQuery(
        SyncTeamId id,
        Username username,
        Name name,
        Email email
) {
}
