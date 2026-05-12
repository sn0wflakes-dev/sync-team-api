package com.sync.team.api.application.outbound.email;

import com.sync.team.api.core.domain.email.EmailType;

import java.util.Map;

public interface EmailTemplateService {
    String processTemplate(String templateName, Map<String, Object> variables);
    String getSubjectForType(EmailType emailType, Map<String, Object> variables);
}