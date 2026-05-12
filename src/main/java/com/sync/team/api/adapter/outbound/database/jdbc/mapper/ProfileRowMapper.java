package com.sync.team.api.adapter.outbound.database.jdbc.mapper;

import com.sync.team.api.core.domain.profile.Bio;
import com.sync.team.api.core.domain.profile.Profile;
import com.sync.team.api.core.domain.profile.Role;
import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.SyncTeamId;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class ProfileRowMapper implements RowMapper<Profile> {
    
    @Override
    public Profile mapRow(ResultSet rs, int rowNum) throws SQLException {
        OffsetDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime().atOffset(ZoneOffset.UTC);
        OffsetDateTime updatedAt = rs.getTimestamp("updated_at").toLocalDateTime().atOffset(ZoneOffset.UTC);
        
        return Profile.builder()
            .userId(SyncTeamId.of(rs.getString("profile_id")))
            .bio(Bio.of(rs.getString("bio")))
            .role(Role.of(rs.getString("role")))
            .createdAt(Timestamp.of(createdAt, createdAt))
            .updatedAt(Timestamp.of(updatedAt, updatedAt))
            .build();
    }
}