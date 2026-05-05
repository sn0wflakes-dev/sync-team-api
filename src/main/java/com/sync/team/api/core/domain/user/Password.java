package com.sync.team.api.core.domain.user;

public sealed interface Password permits HashedPassword, RawPassword {
    String getValue();
}