package com.sync.team.api.adapter.outbound.database.jpa.repository;

import com.sync.team.api.adapter.outbound.database.jpa.entity.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfileJpaRepository extends JpaRepository<ProfileEntity, String> {
    
    @Query("SELECT p FROM ProfileEntity p WHERE p.profileId = :userId")
    Optional<ProfileEntity> findByUserId(@Param("userId") String userId);
    
    @Modifying
    @Query("DELETE FROM ProfileEntity p WHERE p.profileId = :userId")
    void deleteByUserId(@Param("userId") String userId);
}