package com.sync.team.api.adapter.outbound.database.jdbc.mapper;

import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.team.*;
import com.sync.team.api.core.domain.user.SyncTeamId;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TeamRowMapperWithProfiles implements RowMapper<TeamWithProfiles> {
    
    @Override
    public TeamWithProfiles mapRow(ResultSet rs, int rowNum) throws SQLException {
        OffsetDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime().atOffset(ZoneOffset.UTC);
        OffsetDateTime updatedAt = rs.getTimestamp("updated_at").toLocalDateTime().atOffset(ZoneOffset.UTC);
        
        // Parse tags from comma-separated string
        String tagsString = rs.getString("tags");
        List<String> tags = tagsString != null && !tagsString.trim().isEmpty() 
            ? Arrays.asList(tagsString.split(","))
            : List.of();
        
        // Parse member profile URLs
        String profileUrlsString = rs.getString("member_profile_urls");
        List<String> memberProfileUrls = profileUrlsString != null && !profileUrlsString.trim().isEmpty()
            ? Arrays.stream(profileUrlsString.split(","))
                .filter(url -> url != null && !url.trim().isEmpty())
                .collect(Collectors.toList())
            : List.of();
        
        Team team = Team.builder()
            .teamId(TeamId.of(rs.getString("team_id")))
            .teamName(TeamName.of(rs.getString("team_name")))
            .description(TeamDescription.of(rs.getString("description")))
            .slot(TeamSlot.of(rs.getInt("current_members"), rs.getInt("max_members")))
            .recruitmentStatus(RecruitmentStatus.fromValue(rs.getString("recruitment_status")))
            .ownerId(SyncTeamId.of(rs.getString("owner_id")))
            .tags(tags)
            .timestamp(Timestamp.of(createdAt, updatedAt))
            .build();
            
        return new TeamWithProfiles(team, memberProfileUrls);
    }
}