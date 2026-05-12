package com.sync.team.api.application.service;

import com.sync.team.api.adapter.outbound.database.jpa.repository.UserJpaRepository;
import com.sync.team.api.core.domain.user.Email;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserVerificationService {
    
    private final UserJpaRepository userJpaRepository;
    
    @Transactional
    public boolean markUserAsVerified(Email email) {
        log.info("Marking user as verified for email: {}", email.getValue());
        
        var userEntityOptional = userJpaRepository.findByEmail(email.getValue());
        
        if (userEntityOptional.isEmpty()) {
            log.warn("User not found for email: {}", email.getValue());
            return false;
        }
        
        var userEntity = userEntityOptional.get();
        
        if (userEntity.getIsVerified()) {
            log.info("User already verified for email: {}", email.getValue());
            return true;
        }
        
        userEntity.setIsVerified(true);
        userJpaRepository.save(userEntity);
        
        log.info("User successfully marked as verified for email: {}", email.getValue());
        return true;
    }
    
    public boolean isUserVerified(Email email) {
        return userJpaRepository.findByEmail(email.getValue())
                .map(user -> user.getIsVerified() != null && user.getIsVerified())
                .orElse(false);
    }
}