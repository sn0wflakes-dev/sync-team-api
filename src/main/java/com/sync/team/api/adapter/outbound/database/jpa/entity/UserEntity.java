package com.sync.team.api.adapter.outbound.database.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.OffsetDateTime;

@Table(name = "users")
@Entity
@Data
public class UserEntity {
    @Id
    private String userId;

    @Column(name = "first_name", length = 100)
    private String firstName;

    @Column(name = "last_name", length = 100)
    private String lastName;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "password", length = 500)
    private String password;

    @Column(name = "email")
    private String email;

    @Column(name = "is_verified")
    private Boolean isVerified;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
