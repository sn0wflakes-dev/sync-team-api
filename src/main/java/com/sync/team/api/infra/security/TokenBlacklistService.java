package com.sync.team.api.infra.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final StringRedisTemplate redisTemplate;
    private final JwtService jwtService;
    
    private static final String BLACKLIST_KEY_PREFIX = "blacklisted_token:";

    public void blacklistToken(String token) {
        try {
            String tokenId = extractTokenId(token);
            Date expiration = jwtService.extractClaim(token, claims -> claims.getExpiration());
            long ttl = expiration.getTime() - System.currentTimeMillis();
            
            if (ttl > 0) {
                String key = BLACKLIST_KEY_PREFIX + tokenId;
                redisTemplate.opsForValue().set(key, "blacklisted", Duration.ofMillis(ttl));
                log.debug("Token blacklisted: {}", tokenId);
            }
        } catch (Exception e) {
            log.error("Error blacklisting token: {}", e.getMessage());
        }
    }

    public boolean isTokenBlacklisted(String token) {
        try {
            String tokenId = extractTokenId(token);
            String key = BLACKLIST_KEY_PREFIX + tokenId;
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Error checking if token is blacklisted: {}", e.getMessage());
            return false;
        }
    }

    private String extractTokenId(String token) {
        // Use the token itself as ID (or extract JTI if available)
        return Integer.toString(token.hashCode());
    }
}