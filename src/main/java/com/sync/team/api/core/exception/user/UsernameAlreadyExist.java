package com.sync.team.api.core.exception.user;

import com.sync.team.api.core.exception.DomainException;

public class UsernameAlreadyExist extends DomainException {
    private static final String CODE = "USERNAME_ALREADY_EXIST";

    public UsernameAlreadyExist(String username) {
        super(CODE, String.format("Username %s is already used, please use different username", username));
    }
}
