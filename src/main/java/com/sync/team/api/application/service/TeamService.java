package com.sync.team.api.application.service;

import com.sync.team.api.application.inbound.TeamUseCase;
import com.sync.team.api.application.inbound.command.CreateTeamCommand;
import com.sync.team.api.application.inbound.command.TeamsListCommand;
import com.sync.team.api.application.inbound.query.CreateTeamQuery;
import com.sync.team.api.application.inbound.query.TeamsListQuery;
import com.sync.team.api.application.outbound.TeamRepository;
import com.sync.team.api.application.outbound.event.DomainEventPublisher;
import com.sync.team.api.core.domain.event.*;
import com.sync.team.api.core.domain.team.*;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeamService implements TeamUseCase {
    
    private final TeamRepository teamRepository;
    private final DomainEventPublisher eventPublisher;
    
    @Override
    @Transactional(readOnly = true)
    public TeamsListQuery getTeamsList(TeamsListCommand command) {
        log.info("Getting teams list with command: {}", command);
        
        // Determine which scenario to execute
        if (command.userId() != null && command.status() != null) {
            // Scenario 1: Joined or Requested teams
            return getTeamsByUserAndStatus(command);
        } else if (command.excludeUserId() != null) {
            // Scenario 2: Explore teams (exclude user's teams)
            return getTeamsToExplore(command);
        } else {
            // Default: return empty list or all teams
            return TeamsListQuery.builder()
                .message("Berhasil mengambil daftar tim.")
                .teams(new ArrayList<>())
                .type("all")
                .build();
        }
    }
    
    @Override
    @Transactional
    public CreateTeamQuery createTeam(CreateTeamCommand command) {
        log.info("Creating team: {}", command.teamName());
        
        SyncTeamId ownerId = SyncTeamId.of(command.ownerId());
        TeamName teamName = TeamName.of(command.teamName());
        TeamDescription description = TeamDescription.of(command.teamDescription());
        List<String> tags = List.of(command.tag().split(","));
        
        Team team = Team.create(teamName, description, command.teamCount(), ownerId, tags);
        
        // Save team
        teamRepository.save(team);
        
        // Add owner as joined member
        teamRepository.saveTeamMember(team.teamId(), ownerId, "joined");
        
        log.info("Team created successfully with ID: {}", team.teamId().value());
        
        return CreateTeamQuery.builder()
            .teamId(team.teamId().value())
            .message("Tim berhasil dibuat")
            .build();
    }
    
    private TeamsListQuery getTeamsByUserAndStatus(TeamsListCommand command) {
        SyncTeamId userId = SyncTeamId.of(command.userId());
        List<TeamWithProfiles> teams = teamRepository.findTeamsByUserIdAndStatus(userId, command.status());
        
        List<Object> teamResponses = teams.stream()
            .map(teamWithProfiles -> mapTeamToResponseWithProfiles(teamWithProfiles, command.status()))
            .toList();
        
        return TeamsListQuery.builder()
            .message("Berhasil mengambil daftar tim.")
            .teams(teamResponses)
            .type(command.status())
            .build();
    }
    
    private TeamsListQuery getTeamsToExplore(TeamsListCommand command) {
        SyncTeamId excludeUserId = SyncTeamId.of(command.excludeUserId());
        List<Team> teams = teamRepository.findTeamsToExplore(excludeUserId, command.limit());
        
        List<Object> teamResponses = teams.stream()
            .map(this::mapTeamToResponse)
            .toList();
        
        return TeamsListQuery.builder()
            .message("Berhasil mengambil daftar tim.")
            .teams(teamResponses)
            .type("explore")
            .build();
    }
    
    private Object mapTeamToResponse(Team team) {
        // For now, return a simple map. This should be properly mapped to DTOs
        return java.util.Map.of(
            "id", team.teamId().value(),
            "teamName", team.teamName().value(),
            "slotTeam", team.slot().getSlotDisplay(),
            "description", team.description().value(),
            "statusRecruitment", team.recruitmentStatus().getValue(),
            "createdAt", team.timestamp().getCreatedAt().toString(),
            "listTag", team.tags().stream().map(tag -> java.util.Map.of("tag", tag)).toList()
        );
    }
    
    private Object mapTeamToResponseWithProfiles(TeamWithProfiles teamWithProfiles, String status) {
        Team team = teamWithProfiles.team();
        
        if ("joined".equals(status)) {
            // For joined teams, include profileList
            List<java.util.Map<String, String>> profileList = teamWithProfiles.memberProfileUrls().stream()
                .map(url -> java.util.Map.of("presignedUrl", url))
                .toList();
                
            return java.util.Map.of(
                "id", team.teamId().value(),
                "teamName", team.teamName().value(),
                "slotTeam", team.slot().getSlotDisplay(),
                "description", team.description().value(),
                "statusRecruitment", team.recruitmentStatus().getValue(),
                "profileList", profileList
            );
        } else {
            // For requested teams, include listTag and createdAt
            return java.util.Map.of(
                "id", team.teamId().value(),
                "teamName", team.teamName().value(),
                "slotTeam", team.slot().getSlotDisplay(),
                "description", team.description().value(),
                "createdAt", team.timestamp().getCreatedAt().toString(),
                "listTag", team.tags().stream().map(tag -> java.util.Map.of("tag", tag)).toList()
            );
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Object getTeamDetail(String teamId, String userId, String status) {
        log.info("Getting team detail for teamId: {}, userId: {}, status: {}", teamId, userId, status);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId userIdObj = userId != null ? SyncTeamId.of(userId) : null;
        
        Optional<TeamWithProfiles> teamOpt = teamRepository.findTeamDetailById(teamIdObj, userIdObj, status);
        
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teams", null
            );
        }
        
        TeamWithProfiles teamWithProfiles = teamOpt.get();
        Team team = teamWithProfiles.team();
        
        java.util.Map<String, Object> teamData = new java.util.HashMap<>();
        teamData.put("id", team.teamId().value());
        teamData.put("teamName", team.teamName().value());
        teamData.put("slotTeam", team.slot().getSlotDisplay());
        teamData.put("description", team.description().value());
        teamData.put("createdAt", team.timestamp().getCreatedAt().toString());
        teamData.put("listTag", team.tags().stream().map(tag -> java.util.Map.of("tag", tag)).toList());
        
        // Include profile list if user is a member
        if (status != null && "joined".equals(status)) {
            List<java.util.Map<String, String>> profileList = teamWithProfiles.memberProfileUrls().stream()
                .map(url -> java.util.Map.of("profileUrl", url, "name", "Member", "joinedAt", team.timestamp().getCreatedAt().toString()))
                .toList();
            teamData.put("profileList", profileList);
        }
        
        return java.util.Map.of(
            "message", "Berhasil mengambil detail tim",
            "teams", teamData
        );
    }
    
    @Override
    @Transactional
    public Object joinTeam(String teamId, String userId) {
        log.info("User {} requesting to join team {}", userId, teamId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId userIdObj = SyncTeamId.of(userId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId,
                "status", "not_found"
            );
        }
        
        Team team = teamOpt.get();
        
        // Check if user already requested or joined
        if (teamRepository.hasUserRequestedToJoin(teamIdObj, userIdObj)) {
            return java.util.Map.of(
                "message", "Kamu sudah pernah mengirim permintaan ke tim ini",
                "teamId", teamId,
                "status", "already_requested"
            );
        }
        
        // Check if team can accept new members
        if (!team.canJoin()) {
            return java.util.Map.of(
                "message", "Tim sudah penuh atau tidak menerima anggota baru",
                "teamId", teamId,
                "status", "not_accepting"
            );
        }
        
        // Save join request
        teamRepository.saveTeamMember(teamIdObj, userIdObj, "requested");
        
        // Publish team join requested event
        publishTeamJoinRequestedEvent(teamIdObj, userIdObj, team);
        
        return java.util.Map.of(
            "message", "Permintaan bergabung berhasil dikirim",
            "teamId", teamId,
            "status", "requested"
        );
    }
    
    @Override
    @Transactional
    public Object updateTeam(String teamId, String ownerId, String teamName, String teamDescription, String requirements, String tag) {
        log.info("Updating team {} by owner {}", teamId, ownerId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId ownerIdObj = SyncTeamId.of(ownerId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId,
                "teamName", teamName
            );
        }
        
        Team team = teamOpt.get();
        
        // Check ownership
        if (!team.isOwner(ownerIdObj)) {
            return java.util.Map.of(
                "message", "Hanya owner tim yang dapat melakukan update",
                "teamId", teamId,
                "teamName", teamName
            );
        }
        
        // Update team data - create a new team with updated fields
        TeamName newTeamName = teamName != null && !teamName.trim().isEmpty() ? 
            TeamName.of(teamName) : team.teamName();
        TeamDescription newDescription = teamDescription != null && !teamDescription.trim().isEmpty() ? 
            TeamDescription.of(teamDescription) : team.description();
        List<String> newTags = tag != null && !tag.trim().isEmpty() ? 
            List.of(tag.split(",")) : team.tags();
        
        Team updatedTeam = Team.builder()
            .teamId(team.teamId())
            .teamName(newTeamName)
            .description(newDescription)
            .slot(team.slot())
            .recruitmentStatus(team.recruitmentStatus())
            .ownerId(team.ownerId())
            .tags(newTags)
            .timestamp(team.timestamp())
            .build();
        teamRepository.updateTeam(updatedTeam);
        
        return java.util.Map.of(
            "message", "Tim berhasil diperbarui",
            "teamId", teamId,
            "teamName", updatedTeam.teamName().value()
        );
    }
    
    @Override
    @Transactional
    public Object deleteTeam(String teamId, String ownerId) {
        log.info("Deleting team {} by owner {}", teamId, ownerId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId ownerIdObj = SyncTeamId.of(ownerId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        
        // Check ownership
        if (!team.isOwner(ownerIdObj)) {
            return java.util.Map.of(
                "message", "Hanya owner tim yang dapat menghapus tim",
                "teamId", teamId
            );
        }
        
        // Delete team
        teamRepository.deleteById(teamIdObj);
        
        return java.util.Map.of(
            "message", "Tim berhasil dihapus",
            "teamId", teamId
        );
    }
    
    @Override
    @Transactional
    public Object processApplicant(String teamId, String ownerId, String username, String request) {
        log.info("Processing applicant {} for team {} by owner {} with request: {}", 
                username, teamId, ownerId, request);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId ownerIdObj = SyncTeamId.of(ownerId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        
        // Check ownership
        if (!team.isOwner(ownerIdObj)) {
            return java.util.Map.of(
                "message", "Hanya owner tim yang dapat memproses permintaan",
                "teamId", teamId
            );
        }
        
        // Find user by username
        Optional<SyncTeamId> userIdOpt = teamRepository.findUserIdByUsername(username);
        if (userIdOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Pengguna tidak ditemukan",
                "username", username
            );
        }
        
        SyncTeamId userId = userIdOpt.get();
        
        // Check if user has requested to join
        if (!teamRepository.hasUserRequestedToJoin(teamIdObj, userId)) {
            return java.util.Map.of(
                "message", "Pengguna belum mengajukan permintaan ke tim ini",
                "username", username
            );
        }
        
        if ("accepted".equals(request)) {
            // Accept the request - update status to joined
            teamRepository.updateTeamMemberStatus(teamIdObj, userId, "joined");
            
            // Publish accepted event
            publishTeamJoinAcceptedEvent(teamIdObj, userId, team);
            
            return java.util.Map.of(
                "message", "Permintaan bergabung berhasil diterima",
                "userId", userId.getValue(),
                "username", username
            );
        } else if ("rejected".equals(request)) {
            // Reject the request - remove from team_members
            teamRepository.removeTeamMember(teamIdObj, userId);
            
            // Publish rejected event
            publishTeamJoinRejectedEvent(teamIdObj, userId, team);
            
            return java.util.Map.of(
                "message", "Permintaan bergabung berhasil ditolak",
                "userId", userId.getValue(),
                "username", username
            );
        } else {
            return java.util.Map.of(
                "message", "Request harus berupa 'accepted' atau 'rejected'",
                "request", request
            );
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Object getTeamMembers(String teamId, String userId) {
        log.info("Getting team members for team: {} by user: {}", teamId, userId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        List<Object> members = teamRepository.findTeamMembers(teamIdObj);
        
        return java.util.Map.of(
            "message", "Berhasil mengambil daftar anggota tim",
            "teamId", teamId,
            "teamName", team.teamName().value(),
            "members", members
        );
    }
    
    @Override
    @Transactional
    public Object leaveTeam(String teamId, String userId) {
        log.info("User {} leaving team {}", userId, teamId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId userIdObj = SyncTeamId.of(userId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        
        // Check if user is owner
        if (team.isOwner(userIdObj)) {
            return java.util.Map.of(
                "message", "Owner tidak dapat keluar dari tim. Transfer ownership terlebih dahulu",
                "teamId", teamId
            );
        }
        
        // Check if user is in team
        if (!teamRepository.isUserInTeam(teamIdObj, userIdObj)) {
            return java.util.Map.of(
                "message", "Pengguna bukan anggota tim ini",
                "teamId", teamId
            );
        }
        
        // Remove user from team
        teamRepository.removeTeamMember(teamIdObj, userIdObj);
        
        return java.util.Map.of(
            "message", "Berhasil keluar dari tim",
            "teamId", teamId,
            "teamName", team.teamName().value(),
            "userId", userId
        );
    }
    
    @Override
    @Transactional
    public Object removeMember(String teamId, String ownerId, String targetUserId) {
        log.info("Owner {} removing user {} from team {}", ownerId, targetUserId, teamId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId ownerIdObj = SyncTeamId.of(ownerId);
        SyncTeamId targetUserIdObj = SyncTeamId.of(targetUserId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        
        // Check ownership
        if (!team.isOwner(ownerIdObj)) {
            return java.util.Map.of(
                "message", "Hanya owner tim yang dapat mengeluarkan anggota",
                "teamId", teamId
            );
        }
        
        // Check if trying to remove self
        if (ownerIdObj.equals(targetUserIdObj)) {
            return java.util.Map.of(
                "message", "Owner tidak dapat mengeluarkan diri sendiri",
                "teamId", teamId
            );
        }
        
        // Check if target user is in team
        if (!teamRepository.isUserInTeam(teamIdObj, targetUserIdObj)) {
            return java.util.Map.of(
                "message", "Pengguna bukan anggota tim ini",
                "teamId", teamId
            );
        }
        
        // Remove target user from team
        teamRepository.removeTeamMember(teamIdObj, targetUserIdObj);
        
        // Publish member removed event
        publishTeamMemberRemovedEvent(teamIdObj, targetUserIdObj, team, ownerIdObj);
        
        return java.util.Map.of(
            "message", "Anggota berhasil dikeluarkan dari tim",
            "teamId", teamId,
            "teamName", team.teamName().value(),
            "removedUserId", targetUserId
        );
    }
    
    @Override
    @Transactional
    public Object transferOwnership(String teamId, String ownerId, String newOwnerId) {
        log.info("Transferring ownership of team {} from {} to {}", teamId, ownerId, newOwnerId);
        
        TeamId teamIdObj = TeamId.of(teamId);
        SyncTeamId ownerIdObj = SyncTeamId.of(ownerId);
        SyncTeamId newOwnerIdObj = SyncTeamId.of(newOwnerId);
        
        // Check if team exists
        Optional<Team> teamOpt = teamRepository.findById(teamIdObj);
        if (teamOpt.isEmpty()) {
            return java.util.Map.of(
                "message", "Tim tidak ditemukan",
                "teamId", teamId
            );
        }
        
        Team team = teamOpt.get();
        
        // Check ownership
        if (!team.isOwner(ownerIdObj)) {
            return java.util.Map.of(
                "message", "Hanya owner saat ini yang dapat mentransfer kepemilikan",
                "teamId", teamId
            );
        }
        
        // Check if trying to transfer to self
        if (ownerIdObj.equals(newOwnerIdObj)) {
            return java.util.Map.of(
                "message", "Tidak dapat mentransfer kepemilikan ke diri sendiri",
                "teamId", teamId
            );
        }
        
        // Check if new owner is in team
        if (!teamRepository.isUserInTeam(teamIdObj, newOwnerIdObj)) {
            return java.util.Map.of(
                "message", "Target user bukan anggota tim ini",
                "teamId", teamId
            );
        }
        
        // Transfer ownership
        teamRepository.updateTeamOwner(teamIdObj, newOwnerIdObj);
        
        return java.util.Map.of(
            "message", "Kepemilikan tim berhasil dipindahkan",
            "teamId", teamId,
            "teamName", team.teamName().value(),
            "newOwnerId", newOwnerId
        );
    }
    
    // Helper methods for publishing events
    private void publishTeamJoinRequestedEvent(TeamId teamId, SyncTeamId userId, Team team) {
        try {
            // Get user info
            String username = teamRepository.findUsernameById(userId).orElse("Unknown User");
            String userEmail = teamRepository.findUserEmailById(userId).orElse("");
            
            // Get owner info
            String ownerEmail = teamRepository.findUserEmailById(team.ownerId()).orElse("");
            
            TeamJoinRequestedEvent event = TeamJoinRequestedEvent.builder()
                .teamId(teamId.value())
                .teamName(team.teamName().value())
                .userId(userId.getValue())
                .username(username)
                .userEmail(userEmail)
                .ownerId(team.ownerId().getValue())
                .ownerEmail(ownerEmail)
                .build();
                
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish TeamJoinRequestedEvent: {}", e.getMessage());
        }
    }
    
    private void publishTeamJoinAcceptedEvent(TeamId teamId, SyncTeamId userId, Team team) {
        try {
            // Get user info
            String username = teamRepository.findUsernameById(userId).orElse("Unknown User");
            String userEmail = teamRepository.findUserEmailById(userId).orElse("");
            
            // Get owner info
            String ownerEmail = teamRepository.findUserEmailById(team.ownerId()).orElse("");
            
            // Get existing member emails (excluding the new member)
            List<String> existingMemberEmails = teamRepository.findTeamMemberEmails(teamId)
                .stream()
                .filter(email -> !email.equals(userEmail))
                .toList();
            
            TeamJoinAcceptedEvent event = TeamJoinAcceptedEvent.builder()
                .teamId(teamId.value())
                .teamName(team.teamName().value())
                .userId(userId.getValue())
                .username(username)
                .userEmail(userEmail)
                .ownerId(team.ownerId().getValue())
                .ownerEmail(ownerEmail)
                .existingMemberEmails(existingMemberEmails)
                .build();
                
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish TeamJoinAcceptedEvent: {}", e.getMessage());
        }
    }
    
    private void publishTeamJoinRejectedEvent(TeamId teamId, SyncTeamId userId, Team team) {
        try {
            // Get user info
            String username = teamRepository.findUsernameById(userId).orElse("Unknown User");
            String userEmail = teamRepository.findUserEmailById(userId).orElse("");
            
            // Get owner info
            String ownerEmail = teamRepository.findUserEmailById(team.ownerId()).orElse("");
            
            TeamJoinRejectedEvent event = TeamJoinRejectedEvent.builder()
                .teamId(teamId.value())
                .teamName(team.teamName().value())
                .userId(userId.getValue())
                .username(username)
                .userEmail(userEmail)
                .ownerId(team.ownerId().getValue())
                .ownerEmail(ownerEmail)
                .build();
                
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish TeamJoinRejectedEvent: {}", e.getMessage());
        }
    }
    
    private void publishTeamMemberRemovedEvent(TeamId teamId, SyncTeamId removedUserId, Team team, SyncTeamId ownerId) {
        try {
            // Get removed user info
            String removedUsername = teamRepository.findUsernameById(removedUserId).orElse("Unknown User");
            String removedUserEmail = teamRepository.findUserEmailById(removedUserId).orElse("");
            
            // Get owner info
            String ownerUsername = teamRepository.findUsernameById(ownerId).orElse("Team Owner");
            String ownerEmail = teamRepository.findUserEmailById(ownerId).orElse("");
            
            TeamMemberRemovedEvent event = TeamMemberRemovedEvent.builder()
                .teamId(teamId.value())
                .teamName(team.teamName().value())
                .removedUserId(removedUserId.getValue())
                .removedUsername(removedUsername)
                .removedUserEmail(removedUserEmail)
                .ownerId(ownerId.getValue())
                .ownerEmail(ownerEmail)
                .ownerUsername(ownerUsername)
                .build();
                
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish TeamMemberRemovedEvent: {}", e.getMessage());
        }
    }
}