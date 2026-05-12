package com.sync.team.api.adapter.outbound.database.jdbc.repository;

import com.sync.team.api.adapter.outbound.database.jdbc.mapper.TeamRowMapper;
import com.sync.team.api.adapter.outbound.database.jdbc.mapper.TeamRowMapperWithProfiles;
import com.sync.team.api.application.outbound.TeamRepository;
import com.sync.team.api.core.domain.team.Team;
import com.sync.team.api.core.domain.team.TeamId;
import com.sync.team.api.core.domain.team.TeamWithProfiles;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class TeamRepositoryImpl implements TeamRepository {
    
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    
    @Override
    public void save(Team team) {
        String insertStatement = """
            INSERT INTO teams (team_id, team_name, description, current_members, max_members, 
                              recruitment_status, owner_id, tags, created_at, updated_at)
            VALUES (:teamId, :teamName, :description, :currentMembers, :maxMembers, 
                   :recruitmentStatus, :ownerId, :tags, :createdAt, :updatedAt)
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", team.teamId().value())
            .addValue("teamName", team.teamName().value())
            .addValue("description", team.description().value())
            .addValue("currentMembers", team.slot().current())
            .addValue("maxMembers", team.slot().max())
            .addValue("recruitmentStatus", team.recruitmentStatus().getValue())
            .addValue("ownerId", team.ownerId().getValue())
            .addValue("tags", String.join(",", team.tags()))
            .addValue("createdAt", team.timestamp().getCreatedAt())
            .addValue("updatedAt", team.timestamp().getUpdatedAt());
        
        namedParameterJdbcTemplate.update(insertStatement, parameterSource);
        log.debug("Saved team: {}", team.teamId().value());
    }
    
    @Override
    public void saveTeamMember(TeamId teamId, SyncTeamId userId, String status) {
        String insertStatement = """
            INSERT INTO team_members (team_id, user_id, status, joined_at)
            VALUES (:teamId, :userId, :status, :joinedAt)
            ON CONFLICT (team_id, user_id) 
            DO UPDATE SET status = :status, joined_at = :joinedAt
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("userId", userId.getValue())
            .addValue("status", status)
            .addValue("joinedAt", java.time.OffsetDateTime.now());
        
        namedParameterJdbcTemplate.update(insertStatement, parameterSource);
        log.debug("Saved team member: {} to team: {} with status: {}", 
                 userId.getValue(), teamId.value(), status);
    }
    
    @Override
    public Optional<Team> findById(TeamId teamId) {
        String query = "SELECT * FROM teams WHERE team_id = :teamId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value());
        
        try {
            Team team = namedParameterJdbcTemplate.queryForObject(query, parameterSource, new TeamRowMapper());
            return Optional.of(team);
        } catch (EmptyResultDataAccessException e) {
            log.debug("No team found with ID: {}", teamId.value());
            return Optional.empty();
        }
    }
    
    @Override
    public List<TeamWithProfiles> findTeamsByUserIdAndStatus(SyncTeamId userId, String status) {
        String query = """
            SELECT t.*,
                   COALESCE(
                       STRING_AGG(p.profile_image_url, ',' ORDER BY tm2.joined_at), 
                       ''
                   ) as member_profile_urls
            FROM teams t
            INNER JOIN team_members tm ON t.team_id = tm.team_id
            LEFT JOIN team_members tm2 ON t.team_id = tm2.team_id AND tm2.status = 'joined'
            LEFT JOIN profiles p ON tm2.user_id = p.profile_id
            WHERE tm.user_id = :userId AND tm.status = :status
            GROUP BY t.team_id, t.team_name, t.description, t.current_members, t.max_members, 
                     t.recruitment_status, t.owner_id, t.tags, t.created_at, t.updated_at
            ORDER BY t.created_at DESC
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", userId.getValue())
            .addValue("status", status);
        
        return namedParameterJdbcTemplate.query(query, parameterSource, new TeamRowMapperWithProfiles());
    }
    
    @Override
    public List<Team> findTeamsToExplore(SyncTeamId excludeUserId, Integer limit) {
        String query = """
            SELECT t.* FROM teams t
            WHERE t.team_id NOT IN (
                SELECT tm.team_id FROM team_members tm WHERE tm.user_id = :excludeUserId
            )
            AND t.recruitment_status = 'recruiting'
            ORDER BY t.created_at DESC
            LIMIT :limit
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("excludeUserId", excludeUserId.getValue())
            .addValue("limit", limit != null ? limit : 10);
        
        return namedParameterJdbcTemplate.query(query, parameterSource, new TeamRowMapper());
    }
    
    @Override
    public void deleteById(TeamId teamId) {
        String deleteStatement = "DELETE FROM teams WHERE team_id = :teamId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value());
        
        int rowsAffected = namedParameterJdbcTemplate.update(deleteStatement, parameterSource);
        log.debug("Deleted team: {}, rows affected: {}", teamId.value(), rowsAffected);
    }
    
    @Override
    public Optional<TeamWithProfiles> findTeamDetailById(TeamId teamId, SyncTeamId userId, String status) {
        String query = """
            SELECT t.*,
                   COALESCE(
                       STRING_AGG(p.profile_image_url, ',' ORDER BY tm.joined_at), 
                       ''
                   ) as member_profile_urls
            FROM teams t
            LEFT JOIN team_members tm ON t.team_id = tm.team_id AND tm.status = 'joined'
            LEFT JOIN profiles p ON tm.user_id = p.profile_id
            WHERE t.team_id = :teamId
            GROUP BY t.team_id, t.team_name, t.description, t.current_members, t.max_members, 
                     t.recruitment_status, t.owner_id, t.tags, t.created_at, t.updated_at
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value());
        
        try {
            TeamWithProfiles team = namedParameterJdbcTemplate.queryForObject(query, parameterSource, new TeamRowMapperWithProfiles());
            return Optional.of(team);
        } catch (EmptyResultDataAccessException e) {
            log.debug("No team found with ID: {}", teamId.value());
            return Optional.empty();
        }
    }
    
    @Override
    public boolean isUserInTeam(TeamId teamId, SyncTeamId userId) {
        String query = "SELECT COUNT(*) FROM team_members WHERE team_id = :teamId AND user_id = :userId AND status = 'joined'";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("userId", userId.getValue());
        
        Integer count = namedParameterJdbcTemplate.queryForObject(query, parameterSource, Integer.class);
        return count != null && count > 0;
    }
    
    @Override
    public boolean hasUserRequestedToJoin(TeamId teamId, SyncTeamId userId) {
        String query = "SELECT COUNT(*) FROM team_members WHERE team_id = :teamId AND user_id = :userId AND status IN ('joined', 'requested')";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("userId", userId.getValue());
        
        Integer count = namedParameterJdbcTemplate.queryForObject(query, parameterSource, Integer.class);
        return count != null && count > 0;
    }
    
    @Override
    public void updateTeam(Team team) {
        String updateStatement = """
            UPDATE teams SET 
                team_name = :teamName,
                description = :description,
                tags = :tags,
                updated_at = :updatedAt
            WHERE team_id = :teamId
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", team.teamId().value())
            .addValue("teamName", team.teamName().value())
            .addValue("description", team.description().value())
            .addValue("tags", String.join(",", team.tags()))
            .addValue("updatedAt", java.time.OffsetDateTime.now());
        
        int rowsAffected = namedParameterJdbcTemplate.update(updateStatement, parameterSource);
        log.debug("Updated team: {}, rows affected: {}", team.teamId().value(), rowsAffected);
    }

    @Override
    public Optional<SyncTeamId> findUserIdByUsername(String username) {
        String query = "SELECT user_id FROM users WHERE username = :username";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("username", username);
        
        try {
            String userId = namedParameterJdbcTemplate.queryForObject(query, parameterSource, String.class);
            return Optional.of(SyncTeamId.of(userId));
        } catch (EmptyResultDataAccessException e) {
            log.debug("No user found with username: {}", username);
            return Optional.empty();
        }
    }

    @Override
    public void updateTeamMemberStatus(TeamId teamId, SyncTeamId userId, String newStatus) {
        String updateStatement = """
            UPDATE team_members SET 
                status = :status,
                joined_at = :joinedAt
            WHERE team_id = :teamId AND user_id = :userId
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("userId", userId.getValue())
            .addValue("status", newStatus)
            .addValue("joinedAt", java.time.OffsetDateTime.now());
        
        int rowsAffected = namedParameterJdbcTemplate.update(updateStatement, parameterSource);
        log.debug("Updated team member status: {} for user: {} in team: {}, rows affected: {}", 
                 newStatus, userId.getValue(), teamId.value(), rowsAffected);
    }

    @Override
    public void removeTeamMember(TeamId teamId, SyncTeamId userId) {
        String deleteStatement = "DELETE FROM team_members WHERE team_id = :teamId AND user_id = :userId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("userId", userId.getValue());
        
        int rowsAffected = namedParameterJdbcTemplate.update(deleteStatement, parameterSource);
        log.debug("Removed team member: {} from team: {}, rows affected: {}", 
                 userId.getValue(), teamId.value(), rowsAffected);
    }

    @Override
    public List<Object> findTeamMembers(TeamId teamId) {
        String query = """
            SELECT tm.user_id, u.username, u.first_name, u.last_name, 
                   tm.status, tm.joined_at, t.owner_id,
                   COALESCE(p.profile_image_url, '') as profile_url
            FROM team_members tm
            INNER JOIN users u ON tm.user_id = u.user_id
            INNER JOIN teams t ON tm.team_id = t.team_id
            LEFT JOIN profiles p ON u.user_id = p.profile_id
            WHERE tm.team_id = :teamId AND tm.status IN ('joined', 'requested')
            ORDER BY tm.joined_at ASC
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value());
        
        return namedParameterJdbcTemplate.query(query, parameterSource, (rs, rowNum) -> {
            return java.util.Map.of(
                "userId", rs.getString("user_id"),
                "username", rs.getString("username"),
                "name", rs.getString("first_name") + " " + rs.getString("last_name"),
                "status", rs.getString("status"),
                "isOwner", rs.getString("user_id").equals(rs.getString("owner_id")),
                "joinedAt", rs.getTimestamp("joined_at").toLocalDateTime().toString(),
                "profileUrl", rs.getString("profile_url")
            );
        });
    }

    @Override
    public void updateTeamOwner(TeamId teamId, SyncTeamId newOwnerId) {
        String updateStatement = "UPDATE teams SET owner_id = :ownerId WHERE team_id = :teamId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value())
            .addValue("ownerId", newOwnerId.getValue());
        
        int rowsAffected = namedParameterJdbcTemplate.update(updateStatement, parameterSource);
        log.debug("Updated team owner: {} for team: {}, rows affected: {}", 
                 newOwnerId.getValue(), teamId.value(), rowsAffected);
    }

    @Override
    public Optional<String> findUserEmailById(SyncTeamId userId) {
        String query = "SELECT email FROM users WHERE user_id = :userId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", userId.getValue());
        
        try {
            String email = namedParameterJdbcTemplate.queryForObject(query, parameterSource, String.class);
            return Optional.of(email);
        } catch (EmptyResultDataAccessException e) {
            log.debug("No email found for user ID: {}", userId.getValue());
            return Optional.empty();
        }
    }

    @Override
    public Optional<String> findUsernameById(SyncTeamId userId) {
        String query = "SELECT username FROM users WHERE user_id = :userId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", userId.getValue());
        
        try {
            String username = namedParameterJdbcTemplate.queryForObject(query, parameterSource, String.class);
            return Optional.of(username);
        } catch (EmptyResultDataAccessException e) {
            log.debug("No username found for user ID: {}", userId.getValue());
            return Optional.empty();
        }
    }

    @Override
    public List<String> findTeamMemberEmails(TeamId teamId) {
        String query = """
            SELECT u.email 
            FROM team_members tm
            INNER JOIN users u ON tm.user_id = u.user_id
            WHERE tm.team_id = :teamId AND tm.status = 'joined'
            """;
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("teamId", teamId.value());
        
        return namedParameterJdbcTemplate.queryForList(query, parameterSource, String.class);
    }
}