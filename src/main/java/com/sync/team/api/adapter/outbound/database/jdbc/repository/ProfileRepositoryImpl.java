package com.sync.team.api.adapter.outbound.database.jdbc.repository;

import com.sync.team.api.adapter.outbound.database.jdbc.mapper.ProfileRowMapper;
import com.sync.team.api.application.outbound.ProfileRepository;
import com.sync.team.api.core.domain.profile.Profile;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class ProfileRepositoryImpl implements ProfileRepository {
    
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    
    @Override
    public void save(Profile profile) {
        String checkExistingQuery = "SELECT COUNT(*) FROM profiles WHERE profile_id = :userId";
        MapSqlParameterSource checkParams = new MapSqlParameterSource()
            .addValue("userId", profile.userId().getValue());
        
        Integer count = namedParameterJdbcTemplate.queryForObject(checkExistingQuery, checkParams, Integer.class);
        
        if (count != null && count > 0) {
            updateProfile(profile);
        } else {
            insertProfile(profile);
        }
    }
    
    private void insertProfile(Profile profile) {
        String insertStatement = "INSERT INTO profiles (profile_id, bio, role, created_at, updated_at)" +
                " VALUES (:userId, :bio, :role, :createdAt, :updatedAt)";
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", profile.userId().getValue())
            .addValue("bio", profile.bio().value())
            .addValue("role", profile.role().value())
            .addValue("createdAt", profile.createdAt().getCreatedAt())
            .addValue("updatedAt", profile.updatedAt().getUpdatedAt());
        
        namedParameterJdbcTemplate.update(insertStatement, parameterSource);
        log.debug("Inserted new profile for user: {}", profile.userId().getValue());
    }
    
    private void updateProfile(Profile profile) {
        String updateStatement = "UPDATE profiles SET bio = :bio, role = :role, updated_at = :updatedAt" +
                " WHERE profile_id = :userId";
        
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", profile.userId().getValue())
            .addValue("bio", profile.bio().value())
            .addValue("role", profile.role().value())
            .addValue("updatedAt", profile.updatedAt().getUpdatedAt());
        
        namedParameterJdbcTemplate.update(updateStatement, parameterSource);
        log.debug("Updated profile for user: {}", profile.userId().getValue());
    }
    
    @Override
    public Optional<Profile> findByUserId(SyncTeamId userId) {
        String query = "SELECT * FROM profiles WHERE profile_id = :userId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", userId.getValue());
        
        try {
            Profile profile = namedParameterJdbcTemplate.queryForObject(query, parameterSource, new ProfileRowMapper());
            return Optional.of(profile);
        } catch (EmptyResultDataAccessException e) {
            log.debug("No profile found for user: {}", userId.getValue());
            return Optional.empty();
        }
    }
    
    @Override
    public void deleteByUserId(SyncTeamId userId) {
        String deleteStatement = "DELETE FROM profiles WHERE profile_id = :userId";
        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
            .addValue("userId", userId.getValue());
        
        int rowsAffected = namedParameterJdbcTemplate.update(deleteStatement, parameterSource);
        log.debug("Deleted profile for user: {}, rows affected: {}", userId.getValue(), rowsAffected);
    }
}