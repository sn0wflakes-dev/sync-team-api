package com.sync.team.api.adapter.inbound.event;

import com.sync.team.api.application.outbound.email.EmailService;
import com.sync.team.api.application.outbound.email.EmailTemplateService;
import com.sync.team.api.core.domain.email.EmailMessage;
import com.sync.team.api.core.domain.email.EmailType;
import com.sync.team.api.core.domain.event.TeamJoinRequestedEvent;
import com.sync.team.api.core.domain.event.TeamJoinAcceptedEvent;
import com.sync.team.api.core.domain.event.TeamJoinRejectedEvent;
import com.sync.team.api.core.domain.event.TeamMemberRemovedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TeamEventListener {
    
    private final EmailService emailService;
    private final EmailTemplateService emailTemplateService;
    
    @Async
    @EventListener
    public void handleTeamJoinRequested(TeamJoinRequestedEvent event) {
        log.info("Processing team join requested event for user: {} on team: {}", 
                event.getUserId(), event.getTeamId());
        
        try {
            // Send confirmation email to user who requested to join
            sendJoinRequestConfirmationEmail(event);
            
            // Send notification email to team owner
            sendJoinRequestNotificationToOwner(event);
            
            log.info("Team join request emails sent successfully for user: {} on team: {}", 
                    event.getUserId(), event.getTeamId());
        } catch (Exception e) {
            log.error("Failed to send team join request emails for user: {} on team: {}, error: {}", 
                    event.getUserId(), event.getTeamId(), e.getMessage());
        }
    }
    
    @Async
    @EventListener
    public void handleTeamJoinAccepted(TeamJoinAcceptedEvent event) {
        log.info("Processing team join accepted event for user: {} on team: {}", 
                event.getUserId(), event.getTeamId());
        
        try {
            // Send welcome email to new member
            sendJoinAcceptedEmail(event);
            
            // Send notification to existing members about new team member
            sendNewMemberNotificationToTeam(event);
            
            log.info("Team join accepted emails sent successfully for user: {} on team: {}", 
                    event.getUserId(), event.getTeamId());
        } catch (Exception e) {
            log.error("Failed to send team join accepted emails for user: {} on team: {}, error: {}", 
                    event.getUserId(), event.getTeamId(), e.getMessage());
        }
    }
    
    @Async
    @EventListener
    public void handleTeamJoinRejected(TeamJoinRejectedEvent event) {
        log.info("Processing team join rejected event for user: {} on team: {}", 
                event.getUserId(), event.getTeamId());
        
        try {
            sendJoinRejectedEmail(event);
            
            log.info("Team join rejected email sent successfully for user: {} on team: {}", 
                    event.getUserId(), event.getTeamId());
        } catch (Exception e) {
            log.error("Failed to send team join rejected email for user: {} on team: {}, error: {}", 
                    event.getUserId(), event.getTeamId(), e.getMessage());
        }
    }
    
    @Async
    @EventListener
    public void handleTeamMemberRemoved(TeamMemberRemovedEvent event) {
        log.info("Processing team member removed event for user: {} from team: {}", 
                event.getRemovedUserId(), event.getTeamId());
        
        try {
            sendMemberRemovedEmail(event);
            
            log.info("Team member removed email sent successfully for user: {} from team: {}", 
                    event.getRemovedUserId(), event.getTeamId());
        } catch (Exception e) {
            log.error("Failed to send team member removed email for user: {} from team: {}, error: {}", 
                    event.getRemovedUserId(), event.getTeamId(), e.getMessage());
        }
    }
    
    private void sendJoinRequestConfirmationEmail(TeamJoinRequestedEvent event) {
        Map<String, Object> variables = Map.of(
                "username", event.getUsername(),
                "teamName", event.getTeamName(),
                "action", "requested"
        );
        
        EmailMessage message = EmailMessage.builder()
                .to(event.getUserEmail())
                .subject(emailTemplateService.getSubjectForType(EmailType.TEAM_NOTIFICATION, variables))
                .templateName("email/team-join-requested")
                .emailType(EmailType.TEAM_NOTIFICATION)
                .variables(variables)
                .build();
        
        emailService.sendEmail(message);
    }
    
    private void sendJoinRequestNotificationToOwner(TeamJoinRequestedEvent event) {
        Map<String, Object> variables = Map.of(
                "ownerName", "Team Owner",
                "username", event.getUsername(),
                "teamName", event.getTeamName()
        );
        
        EmailMessage message = EmailMessage.builder()
                .to(event.getOwnerEmail())
                .subject("New Join Request for " + event.getTeamName())
                .templateName("email/team-join-request-notification")
                .emailType(EmailType.TEAM_NOTIFICATION)
                .variables(variables)
                .build();
        
        emailService.sendEmail(message);
    }
    
    private void sendJoinAcceptedEmail(TeamJoinAcceptedEvent event) {
        Map<String, Object> variables = Map.of(
                "username", event.getUsername(),
                "teamName", event.getTeamName(),
                "action", "accepted"
        );
        
        EmailMessage message = EmailMessage.builder()
                .to(event.getUserEmail())
                .subject("Welcome to " + event.getTeamName() + "!")
                .templateName("email/team-join-accepted")
                .emailType(EmailType.TEAM_INVITATION)
                .variables(variables)
                .build();
        
        emailService.sendEmail(message);
    }
    
    private void sendNewMemberNotificationToTeam(TeamJoinAcceptedEvent event) {
        Map<String, Object> variables = Map.of(
                "newMemberName", event.getUsername(),
                "teamName", event.getTeamName()
        );
        
        // Send to all existing team members
        for (String memberEmail : event.getExistingMemberEmails()) {
            EmailMessage message = EmailMessage.builder()
                    .to(memberEmail)
                    .subject("New member joined " + event.getTeamName())
                    .templateName("email/team-new-member-notification")
                    .emailType(EmailType.TEAM_NOTIFICATION)
                    .variables(variables)
                    .build();
            
            emailService.sendEmail(message);
        }
    }
    
    private void sendJoinRejectedEmail(TeamJoinRejectedEvent event) {
        Map<String, Object> variables = Map.of(
                "username", event.getUsername(),
                "teamName", event.getTeamName(),
                "action", "rejected"
        );
        
        EmailMessage message = EmailMessage.builder()
                .to(event.getUserEmail())
                .subject("Update on your request to join " + event.getTeamName())
                .templateName("email/team-join-rejected")
                .emailType(EmailType.TEAM_NOTIFICATION)
                .variables(variables)
                .build();
        
        emailService.sendEmail(message);
    }
    
    private void sendMemberRemovedEmail(TeamMemberRemovedEvent event) {
        Map<String, Object> variables = Map.of(
                "username", event.getRemovedUsername(),
                "teamName", event.getTeamName(),
                "ownerName", event.getOwnerUsername()
        );
        
        EmailMessage message = EmailMessage.builder()
                .to(event.getRemovedUserEmail())
                .subject("You have been removed from " + event.getTeamName())
                .templateName("email/team-member-removed")
                .emailType(EmailType.TEAM_NOTIFICATION)
                .variables(variables)
                .build();
        
        emailService.sendEmail(message);
    }
}