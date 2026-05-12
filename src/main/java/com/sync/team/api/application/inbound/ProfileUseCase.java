package com.sync.team.api.application.inbound;

import com.sync.team.api.application.inbound.command.ProfileUpdateCommand;
import com.sync.team.api.application.inbound.query.ProfileUpdateQuery;

public interface ProfileUseCase {
    ProfileUpdateQuery updateProfile(ProfileUpdateCommand command);
}