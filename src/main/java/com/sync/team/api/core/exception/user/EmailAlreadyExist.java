package com.sync.team.api.core.exception.user;

import com.sync.team.api.core.exception.DomainException;

public class EmailAlreadyExist extends DomainException {

    private static final String CODE = "EMAIL_ALREADY_EXIST";

    public EmailAlreadyExist(String email) {
        super(CODE, String.format("Email %s is already used, please use different email", email));
    }
}
