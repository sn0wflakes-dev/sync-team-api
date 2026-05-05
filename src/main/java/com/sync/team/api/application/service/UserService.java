package com.sync.team.api.application.service;

import com.sync.team.api.adapter.outbound.database.jpa.repository.UserJpaRepository;
import com.sync.team.api.application.inbound.UserUseCase;
import com.sync.team.api.application.inbound.command.UserRegisterCommand;
import com.sync.team.api.application.inbound.mapper.UserMapper;
import com.sync.team.api.application.inbound.query.UserRegisterQuery;
import com.sync.team.api.application.outbound.repository.UserRepository;
import com.sync.team.api.core.domain.user.HashedPassword;
import com.sync.team.api.core.domain.user.User;
import com.sync.team.api.core.exception.user.EmailAlreadyExist;
import com.sync.team.api.core.exception.user.UsernameAlreadyExist;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserUseCase {

    private static final Logger log = LogManager.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserJpaRepository userJpaRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userJpaRepository = userJpaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserRegisterQuery registerUser(UserRegisterCommand command) {
        try {
            userJpaRepository.findByUsername(command.username().getValue()).ifPresent(
                    data -> {
                        throw new UsernameAlreadyExist(command.username().getValue());
                    }
            );

            userJpaRepository.findByEmail(command.email().getValue()).ifPresent(
                    data -> {
                        throw new EmailAlreadyExist(command.email().getValue());
                    }
            );

            String passwordHash = passwordEncoder.encode(command.password().getValue());

            User user = UserMapper.registerCommandToDomain(command, HashedPassword.of(passwordHash));

            UserRegisterQuery userRegisterQuery = UserMapper.userDomainToRegisterQuery(userRepository.addUser(user));

            log.info("Success adding user with username : {}", userRegisterQuery.username().getValue());

            return userRegisterQuery;

        } catch (Exception e) {
            log.error("Failed to add user with username : {}", command.username().getValue());
            log.error("Detail Error : {}", e.getMessage());
            throw e;
        }
    }
}
