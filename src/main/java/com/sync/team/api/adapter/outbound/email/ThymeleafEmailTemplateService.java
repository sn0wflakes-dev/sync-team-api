package com.sync.team.api.adapter.outbound.email;

import com.sync.team.api.application.outbound.email.EmailTemplateService;
import com.sync.team.api.core.domain.email.EmailType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThymeleafEmailTemplateService implements EmailTemplateService {
    
    private final TemplateEngine templateEngine;
    
    @Override
    public String processTemplate(String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context();
            context.setVariables(variables);
            
            return templateEngine.process(templateName, context);
        } catch (Exception e) {
            log.error("Failed to process template: {}, error: {}", templateName, e.getMessage());
            throw new RuntimeException("Failed to process email template", e);
        }
    }
    
    @Override
    public String getSubjectForType(EmailType emailType, Map<String, Object> variables) {
        return switch (emailType) {
            case WELCOME -> "Welcome to SyncTeam - Let's Get Started!";
            case OTP_VERIFICATION -> "Your SyncTeam Verification Code";
            case PASSWORD_RESET -> "Reset Your SyncTeam Password";
            case TEAM_INVITATION -> "You've been invited to join " + variables.getOrDefault("teamName", "a team");
            case TEAM_NOTIFICATION -> {
                String action = (String) variables.getOrDefault("action", "");
                String teamName = (String) variables.getOrDefault("teamName", "a team");
                yield switch (action) {
                    case "requested" -> "Your request to join " + teamName + " has been submitted";
                    case "accepted" -> "Welcome to " + teamName + "! 🎉";
                    case "rejected" -> "Update on your request to join " + teamName;
                    default -> "SyncTeam Team Notification";
                };
            }
        };
    }
}