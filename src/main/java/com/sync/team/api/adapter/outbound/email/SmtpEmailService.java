package com.sync.team.api.adapter.outbound.email;

import com.sync.team.api.application.outbound.email.EmailService;
import com.sync.team.api.application.outbound.email.EmailTemplateService;
import com.sync.team.api.core.domain.email.EmailMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmtpEmailService implements EmailService {
    
    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;
    
    @Override
    public void sendEmail(EmailMessage emailMessage) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
            
            helper.setTo(emailMessage.getTo());
            helper.setSubject(templateService.getSubjectForType(emailMessage.getEmailType(), emailMessage.getVariables()));
            
            String content = templateService.processTemplate(emailMessage.getTemplateName(), emailMessage.getVariables());
            helper.setText(content, true);
            
            mailSender.send(mimeMessage);
            log.info("Email sent successfully to: {}, type: {}", emailMessage.getTo(), emailMessage.getEmailType());
            
        } catch (MessagingException e) {
            log.error("Failed to send email to: {}, type: {}, error: {}", 
                     emailMessage.getTo(), emailMessage.getEmailType(), e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
}