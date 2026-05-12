package com.sync.team.api.adapter.outbound.database.jdbc.mapper;

import com.sync.team.api.core.domain.shared.Timestamp;
import com.sync.team.api.core.domain.user.*;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;

@Component
public class UserRowMapper implements RowMapper<User> {

    @Override
    public User mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
        return User.reconstruct(
                SyncTeamId.of(rs.getString("user_id")),
                Name.of(rs.getString("first_name"), rs.getString("last_name")),
                Username.of(rs.getString("username")),
                Email.of(rs.getString("email")),
                HashedPassword.of(rs.getString("password")),
                Timestamp.of(rs.getObject("created_at", OffsetDateTime.class), rs.getObject("updated_at", OffsetDateTime.class))
        );
    }
}
