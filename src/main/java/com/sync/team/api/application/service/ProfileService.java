package com.sync.team.api.application.service;

import com.sync.team.api.application.inbound.ProfileUseCase;
import com.sync.team.api.application.inbound.command.ProfileUpdateCommand;
import com.sync.team.api.application.inbound.query.ProfileUpdateQuery;
import com.sync.team.api.application.outbound.ProfileRepository;
import com.sync.team.api.core.domain.profile.Bio;
import com.sync.team.api.core.domain.profile.Profile;
import com.sync.team.api.core.domain.profile.Role;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProfileService implements ProfileUseCase {
    
    private final ProfileRepository profileRepository;
    
    @Override
    @Transactional
    public ProfileUpdateQuery updateProfile(ProfileUpdateCommand command) {
        log.info("Updating profile for user: {}", command.userId());
        
        SyncTeamId userId = SyncTeamId.of(command.userId());
        Bio bio = Bio.of(command.bio());
        Role role = Role.of(command.role());
        
        Optional<Profile> existingProfile = profileRepository.findByUserId(userId);
        
        Profile profile;
        if (existingProfile.isPresent()) {
            profile = existingProfile.get().updateProfile(bio, role);
            log.debug("Updated existing profile for user: {}", command.userId());
        } else {
            profile = Profile.create(userId, bio, role);
            log.debug("Created new profile for user: {}", command.userId());
        }
        
        profileRepository.save(profile);
        
        return ProfileUpdateQuery.builder()
            .message("Profile updated successfully")
            .build();
    }
}