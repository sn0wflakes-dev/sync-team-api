package com.sync.team.api.adapter.outbound.database.jdbc.repository;

import com.sync.team.api.adapter.outbound.database.jdbc.mapper.UserRowMapper;
import com.sync.team.api.application.outbound.repository.UserRepository;
import com.sync.team.api.core.domain.user.User;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public UserRepositoryImpl(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    @Override
    public User addUser(User user) {
        String statement = "INSERT INTO users (user_id, first_name, last_name, username, password, email, created_at, updated_at)" +
                " VALUES (:userId, :firstName, :lastName, :username, :password, :email, :createdAt, :updatedAt) RETURNING *";

        MapSqlParameterSource parameterSource = new MapSqlParameterSource()
                .addValue("userId", user.getId().getValue())
                .addValue("firstName", user.getName().getFirstName())
                .addValue("lastName", user.getName().getLastName())
                .addValue("username", user.getUsername().getValue())
                .addValue("password", user.getPassword().getValue())
                .addValue("email", user.getEmail().getValue())
                .addValue("createdAt", user.getTimestamp().getCreatedAt())
                .addValue("updatedAt", user.getTimestamp().getUpdatedAt());


        return namedParameterJdbcTemplate.queryForObject(statement, parameterSource, new UserRowMapper());
    }
}
