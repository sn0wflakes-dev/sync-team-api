package com.sync.team.api.adapter.outbound.otp;

import com.sync.team.api.application.outbound.otp.OtpRepository;
import com.sync.team.api.core.domain.otp.Otp;
import com.sync.team.api.core.domain.otp.OtpCode;
import com.sync.team.api.core.domain.otp.OtpType;
import com.sync.team.api.core.domain.user.Email;
import com.sync.team.api.core.domain.user.SyncTeamId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@Repository
@RequiredArgsConstructor
public class RedisOtpRepository implements OtpRepository {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    @Override
    public void save(Otp otp) {
        try {
            String key = generateKey(otp.getUserId(), otp.getType());
            String value = serializeOtp(otp);
            
            // Calculate TTL based on expiration time
            Duration ttl = Duration.between(LocalDateTime.now(), otp.getExpiresAt());
            
            redisTemplate.opsForValue().set(key, value, ttl);
            
            // Also store by email-code-type for verification lookup
            String emailKey = generateEmailKey(otp.getEmail(), otp.getCode(), otp.getType());
            redisTemplate.opsForValue().set(emailKey, otp.getUserId().getValue().toString(), ttl);
            
            log.debug("OTP saved to Redis with key: {} and TTL: {}", key, ttl);
        } catch (Exception e) {
            log.error("Failed to save OTP to Redis", e);
            throw new RuntimeException("Failed to save OTP", e);
        }
    }
    
    @Override
    public Optional<Otp> findByUserIdAndType(SyncTeamId userId, OtpType type) {
        try {
            String key = generateKey(userId, type);
            String value = redisTemplate.opsForValue().get(key);
            
            if (value == null) {
                log.debug("OTP not found in Redis for key: {}", key);
                return Optional.empty();
            }
            
            return Optional.of(deserializeOtp(value));
        } catch (Exception e) {
            log.error("Failed to deserialize OTP from Redis", e);
            return Optional.empty();
        }
    }
    
    @Override
    public Optional<Otp> findByEmailAndCodeAndType(Email email, OtpCode code, OtpType type) {
        String emailKey = generateEmailKey(email, code, type);
        String userIdString = redisTemplate.opsForValue().get(emailKey);
        
        if (userIdString == null) {
            log.debug("OTP not found in Redis for email key: {}", emailKey);
            return Optional.empty();
        }
        
        try {
            SyncTeamId userId = SyncTeamId.of(userIdString);
            return findByUserIdAndType(userId, type);
        } catch (Exception e) {
            log.error("Failed to parse user ID from Redis: {}", userIdString, e);
            return Optional.empty();
        }
    }
    
    @Override
    public void markAsUsed(SyncTeamId userId, OtpType type) {
        try {
            Optional<Otp> otpOptional = findByUserIdAndType(userId, type);
            if (otpOptional.isPresent()) {
                Otp usedOtp = otpOptional.get().markAsUsed();
                save(usedOtp);
                log.debug("OTP marked as used for user: {} and type: {}", userId.getValue(), type);
            }
        } catch (Exception e) {
            log.error("Failed to mark OTP as used", e);
        }
    }
    
    @Override
    public void deleteByUserIdAndType(SyncTeamId userId, OtpType type) {
        String key = generateKey(userId, type);
        Boolean deleted = redisTemplate.delete(key);
        log.debug("OTP deleted from Redis for key: {}, success: {}", key, deleted);
    }
    
    private String generateKey(SyncTeamId userId, OtpType type) {
        return String.format("otp:%s:%s", userId.getValue(), type.name());
    }
    
    private String generateEmailKey(Email email, OtpCode code, OtpType type) {
        return String.format("otp:email:%s:%s:%s", email.getValue(), code.getValue(), type.name());
    }
    
    private String serializeOtp(Otp otp) {
        return String.format("%s|%s|%s|%s|%s|%s|%s",
                otp.getUserId().getValue(),
                otp.getEmail().getValue(),
                otp.getCode().getValue(),
                otp.getType().name(),
                otp.getGeneratedAt().toString(),
                otp.getExpiresAt().toString(),
                otp.isUsed()
        );
    }
    
    private Otp deserializeOtp(String value) {
        String[] parts = value.split("\\|");
        
        return Otp.builder()
                .userId(SyncTeamId.of(parts[0]))
                .email(Email.of(parts[1]))
                .code(OtpCode.of(parts[2]))
                .type(OtpType.valueOf(parts[3]))
                .generatedAt(LocalDateTime.parse(parts[4]))
                .expiresAt(LocalDateTime.parse(parts[5]))
                .isUsed(Boolean.parseBoolean(parts[6]))
                .build();
    }
}