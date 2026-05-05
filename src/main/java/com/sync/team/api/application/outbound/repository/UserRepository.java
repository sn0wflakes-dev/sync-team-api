package com.sync.team.api.application.outbound.repository;

import com.sync.team.api.core.domain.user.User;

public interface UserRepository {
    User addUser(User user);
}
