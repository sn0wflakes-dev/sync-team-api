package com.sync.team.api.adapter.inbound.event;

import com.sync.team.api.application.outbound.email.EmailService;
import com.sync.team.api.core.domain.email.EmailMessage;
import com.sync.team.api.core.domain.email.EmailType;
import com.sync.team.api.core.domain.event.UserRegisteredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRegistrationEventListener {
    
    private final EmailService emailService;
    
    @Async("eventTaskExecutor")
    @EventListener
    public void handleUserRegistered(UserRegisteredEvent event) {
        log.info("Processing user registration event for user: {}", event.getUserId().getValue());
        
        try {
            EmailMessage welcomeEmail = EmailMessage.builder()
                    .to(event.getEmail().getValue())
                    .templateName("email/welcome")
                    .emailType(EmailType.WELCOME)
                    .variables(Map.of(
                            "username", event.getUsername().getValue(),
                            "fullName", event.getName().getFullName(),
                            "userId", event.getUserId().getValue().toString(),
                            "registrationDate", event.getRegisteredAt().toLocalDate().toString()
                    ))
                    .build();
            
            emailService.sendEmail(welcomeEmail);
            log.info("Welcome email sent successfully to user: {}", event.getUserId().getValue());
            
        } catch (Exception e) {
            log.error("Failed to send welcome email to user: {}, error: {}", 
                     event.getUserId().getValue(), e.getMessage());
        }
    }
}