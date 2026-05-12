package com.sync.team.api.application.outbound.email;

import com.sync.team.api.core.domain.email.EmailMessage;

public interface EmailService {
    void sendEmail(EmailMessage emailMessage);
}